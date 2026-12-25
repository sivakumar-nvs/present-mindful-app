# Present for Android

Present is a small Android app that shows a mindful pause when you open apps you choose. It is designed around the reference screen: **Nevermind** returns to Home; **Open for 5 min** dismisses the reminder and returns you to Home when the five minutes end.

## Android availability

**Do not install the current APK.** Google Play Protect blocked the sideloaded build, so its release download has been removed. There is no Google Play reviewed version available yet. Do not disable Play Protect or use an APK mirror to get around the block.

Present uses an Android Accessibility service to notice which app is in the foreground, then displays a reminder only for apps you selected. Its service is configured without access to window contents. Present does not read messages, passwords, or screen text, and does not transmit app activity. You can turn the service off in Android Accessibility settings at any time. The app has no Internet, contacts, storage, or location permission.

The app source remains public for review. A Play Store release would need a proper review and distribution process before it can be recommended for installation.

Android does not allow one app to force-stop another app. When you choose **Nevermind** or the timer ends, Present sends the phone to Home. The next time you open a selected app, the reminder appears again.

The web version at the repository’s Pages URL is only a preview; it cannot watch or close other phone apps. This native Android project provides the actual app-switch reminder behavior. iPhone needs a separate Screen Time based app and is not supported by this APK.
