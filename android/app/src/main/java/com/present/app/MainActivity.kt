package com.present.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences(PresentAccessibilityService.PREFS, MODE_PRIVATE) }
    private val options = listOf(
        AppChoice("Instagram", "Reels, feed and Explore", "com.instagram.android"),
        AppChoice("TikTok", "For You and video feed", "com.zhiliaoapp.musically"),
        AppChoice("YouTube", "Includes Shorts and videos", "com.google.android.youtube")
    )
    private lateinit var permissionStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 13, 37)
        window.navigationBarColor = Color.rgb(8, 13, 37)
        window.decorView.systemUiVisibility = 0
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        if (::permissionStatus.isInitialized) updatePermissionStatus()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(16), dp(22), dp(28))
            setBackgroundColor(Color.rgb(247, 248, 252))
        }
        val scroll = ScrollView(this).apply { addView(page) }
        setContentView(scroll)

        page.addView(TextView(this).apply {
            text = "✳  present"
            textSize = 22f
            setTextColor(Color.rgb(23, 40, 95))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        page.addView(TextView(this).apply {
            text = "A small pause before the scroll."
            textSize = 30f
            setTextColor(Color.rgb(22, 29, 53))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(0, dp(30), 0, dp(8))
        })
        page.addView(TextView(this).apply {
            text = "Choose the apps where you’d like a gentle reminder. When you open one, Present gives you a moment to decide."
            textSize = 15f
            setTextColor(Color.rgb(104, 111, 132))
            setLineSpacing(dp(3).toFloat(), 1f)
        })

        page.addView(TextView(this).apply {
            text = "Privacy: Present checks only which app is open. It cannot read messages, passwords, or screen text, and it sends no app activity off this phone. You can switch the service off anytime in Android Settings."
            textSize = 13f
            setTextColor(Color.rgb(75, 83, 105))
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(2), dp(16), dp(2), 0)
        })

        val permissionCard = card()
        permissionCard.addView(TextView(this).apply {
            text = "APP OPEN REMINDERS"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(103, 112, 143))
            typeface = Typeface.DEFAULT_BOLD
        })
        permissionStatus = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(43, 51, 76))
            setPadding(0, dp(9), 0, dp(13))
        }
        permissionCard.addView(permissionStatus)
        permissionCard.addView(actionButton("Enable reminders") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        page.addView(permissionCard, marginTop(dp(25)))

        page.addView(TextView(this).apply {
            text = "Your mindful apps"
            textSize = 18f
            setTextColor(Color.rgb(22, 29, 53))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(dp(2), dp(27), 0, dp(11))
        })
        val saved = prefs.getStringSet(PresentAccessibilityService.KEY_APPS, null)
        options.forEach { option ->
            val row = card().apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(68)
                setPadding(dp(15), dp(8), dp(12), dp(8))
            }
            val textColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            textColumn.addView(TextView(this).apply {
                text = option.name
                textSize = 16f
                setTextColor(Color.rgb(36, 42, 61))
                typeface = Typeface.DEFAULT_BOLD
            })
            textColumn.addView(TextView(this).apply {
                text = option.note
                textSize = 12f
                setTextColor(Color.rgb(117, 124, 144))
                setPadding(0, dp(4), 0, 0)
            })
            row.addView(textColumn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val checked = saved?.contains(option.packageName) ?: (option.packageName == "com.instagram.android")
            row.addView(CheckBox(this).apply {
                isChecked = checked
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.rgb(49, 92, 255))
                contentDescription = "Remind me before opening ${option.name}"
                setOnCheckedChangeListener { _, isChecked ->
                    val current = currentApps()
                    if (isChecked) current.add(option.packageName) else current.remove(option.packageName)
                    prefs.edit().putStringSet(PresentAccessibilityService.KEY_APPS, current).apply()
                }
            })
            page.addView(row, marginTop(dp(8)))
        }

        page.addView(TextView(this).apply {
            text = "When time is up, Present takes you back to your Home screen. Android doesn’t let apps force-stop other apps."
            textSize = 12f
            setTextColor(Color.rgb(117, 124, 144))
            setLineSpacing(dp(2).toFloat(), 1f)
            setPadding(dp(2), dp(18), dp(2), 0)
        })
        updatePermissionStatus()
    }

    private fun updatePermissionStatus() {
        val enabled = isServiceEnabled()
        permissionStatus.text = if (enabled) {
            "Present is on. Your selected apps will show a pause screen when opened."
        } else {
            "One Android setting is needed so Present can notice when a selected app opens."
        }
    }

    private fun isServiceEnabled(): Boolean {
        val expected = ComponentName(this, PresentAccessibilityService::class.java).flattenToString()
        val active = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return active.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun currentApps(): MutableSet<String> {
        val stored = prefs.getStringSet(PresentAccessibilityService.KEY_APPS, null)
        return (stored ?: setOf("com.instagram.android")).toMutableSet()
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = rounded(Color.WHITE, dp(20).toFloat(), Color.rgb(231, 233, 240))
    }

    private fun actionButton(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        background = rounded(Color.rgb(49, 92, 255), dp(14).toFloat())
        minHeight = dp(48)
        isClickable = true
        isFocusable = true
        setOnClickListener { animate().scaleX(0.98f).scaleY(0.98f).setDuration(80).withEndAction {
            animate().scaleX(1f).scaleY(1f).setDuration(100).start(); onClick()
        }.start() }
    }

    private fun rounded(fill: Int, radius: Float, stroke: Int? = null) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = radius
        if (stroke != null) setStroke(dp(1), stroke)
    }

    private fun marginTop(value: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = value }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private data class AppChoice(val name: String, val note: String, val packageName: String)
}
