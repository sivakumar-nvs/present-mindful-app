package com.present.app

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.animation.ValueAnimator
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PresentAccessibilityService : AccessibilityService() {
    companion object {
        const val PREFS = "present"
        const val KEY_APPS = "monitored_apps"
        private const val SESSION_MS = 5 * 60 * 1000L
        private const val DAILY_GOAL = 10
        private val APP_NAMES = mapOf(
            "com.instagram.android" to "Instagram",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.google.android.youtube" to "YouTube"
        )
    }

    private val main = Handler(Looper.getMainLooper())
    private val prefs by lazy { getSharedPreferences(PREFS, MODE_PRIVATE) }
    private var windowManager: WindowManager? = null
    private var prompt: FrameLayout? = null
    private var currentPackage: String? = null
    private var breathing: ValueAnimator? = null
    private var allowedPackage: String? = null
    private var allowedUntil = 0L
    private var pendingEnd: Runnable? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (packageName == applicationContext.packageName) return
        currentPackage = packageName
        val monitored = prefs.getStringSet(KEY_APPS, null) ?: setOf("com.instagram.android")
        if (packageName !in monitored || packageName !in APP_NAMES.keys) {
            hidePrompt()
            return
        }
        if (allowedPackage == packageName && SystemClock.elapsedRealtime() < allowedUntil) {
            hidePrompt()
            return
        }
        if (allowedPackage == packageName && SystemClock.elapsedRealtime() >= allowedUntil) {
            endAllowedSession(packageName)
            return
        }
        if (prompt == null) showPrompt(packageName)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        pendingEnd?.let(main::removeCallbacks)
        hidePrompt()
        super.onDestroy()
    }

    private fun showPrompt(packageName: String) {
        if (prompt != null) return
        val name = APP_NAMES[packageName] ?: return
        val background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(12, 25, 78), Color.rgb(17, 46, 143), Color.rgb(7, 13, 39)))
        val root = FrameLayout(this).apply {
            setBackground(background)
            isClickable = true
            isFocusable = true
            contentDescription = "Mindful reminder before opening $name"
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(30), 0, dp(30), dp(24))
        }
        val center = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        val logo = TextView(this).apply {
            text = "✳"
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setBackground(rounded(Color.rgb(56, 57, 78), dp(26).toFloat()))
            elevation = dp(8).toFloat()
        }
        val logoBox = LinearLayout.LayoutParams(dp(112), dp(112)).apply { bottomMargin = dp(32) }
        content.addView(logo, logoBox)
        breathing?.cancel()
        breathing = ValueAnimator.ofFloat(0.96f, 1.04f).apply {
            duration = 1200
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { animator ->
                val size = animator.animatedValue as Float
                logo.scaleX = size
                logo.scaleY = size
                logo.rotation = (size - 1f) * 35f
            }
            start()
        }

        content.addView(label("Open $name?", 27f, Color.WHITE, true).apply { gravity = Gravity.CENTER })
        content.addView(label("Don’t open this app more than $DAILY_GOAL times today", 15f, 0xFFE2E7F9.toInt(), false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(16))
        })
        val count = todayCount()
        content.addView(label("$count/$DAILY_GOAL Opens Today", 15f, 0xFFDBE2F7.toInt(), false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(48))
        })

        val nevermind = TextView(this).apply {
            text = "Nevermind"
            textSize = 17f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackground(rounded(Color.rgb(27, 78, 255), dp(40).toFloat()))
            minHeight = dp(64)
            isClickable = true
            isFocusable = true
            setOnClickListener { animatePress(this) { leaveApp() } }
        }
        content.addView(nevermind, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(64)))

        val open = TextView(this).apply {
            text = "Open $name for 5 min"
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackground(rounded(0x263F65FF, dp(22).toFloat()))
            minHeight = dp(58)
            isClickable = true
            isFocusable = true
            setOnClickListener { animatePress(this) { allowFiveMinutes(packageName) } }
        }
        val openParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58)).apply { topMargin = dp(10) }
        content.addView(open, openParams)
        content.addView(label("A little pause, then back to your day.", 12f, 0xFFB9C3E2.toInt(), false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(19), 0, 0)
        })
        root.addView(content, center)

        val layout = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        try {
            windowManager?.addView(root, layout)
            prompt = root
            root.alpha = 0.94f
            root.animate().alpha(1f).setDuration(180).start()
        } catch (_: Exception) {
            prompt = null
        }
    }

    private fun allowFiveMinutes(packageName: String) {
        allowedPackage = packageName
        allowedUntil = SystemClock.elapsedRealtime() + SESSION_MS
        prefs.edit().putInt(todayKey(), todayCount() + 1).apply()
        hidePrompt()
        pendingEnd?.let(main::removeCallbacks)
        val end = Runnable { endAllowedSession(packageName) }
        pendingEnd = end
        main.postDelayed(end, SESSION_MS)
    }

    private fun endAllowedSession(packageName: String) {
        if (allowedPackage != packageName) return
        allowedUntil = 0L
        allowedPackage = null
        pendingEnd = null
        if (currentPackage == packageName) performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun leaveApp() {
        allowedUntil = 0L
        allowedPackage = null
        pendingEnd?.let(main::removeCallbacks)
        pendingEnd = null
        hidePrompt()
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun hidePrompt() {
        val old = prompt ?: return
        prompt = null
        breathing?.cancel()
        breathing = null
        try { windowManager?.removeView(old) } catch (_: Exception) { }
    }

    private fun todayCount(): Int = prefs.getInt(todayKey(), 0)

    private fun todayKey(): String = "opens_" + SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    private fun label(text: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setLineSpacing(dp(4).toFloat(), 1f)
    }

    private fun rounded(fill: Int, radius: Float) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = radius
    }

    private fun animatePress(view: TextView, action: () -> Unit) {
        view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction { action() }.start()
        }.start()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
