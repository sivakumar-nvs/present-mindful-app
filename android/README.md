# Present for Android

Present is a small Android app that shows a mindful pause when you open apps you choose. It is designed around the reference screen: **Nevermind** returns to Home; **Open for 5 min** dismisses the reminder and returns you to Home when the five minutes end.

## Install on your Android phone

1. Download **Present-Android.apk** from [the latest GitHub release](https://github.com/sivakumar-nvs/present-mindful-app/releases/latest).
2. Open the downloaded APK and follow Android’s install prompt. If Android asks, allow your browser or Files app to install this APK.
3. Open **Present**, tap **Enable reminders**, then turn on **Present app reminders** in Android Accessibility settings.
4. Return to Present and choose the apps you want it to watch.

Present uses an Android Accessibility service to notice when a selected app opens and to display the reminder above it. This permission is granted and can be turned off by you in Android settings. Present does not read screen contents or send app activity anywhere.

Android does not allow one app to force-stop another app. When you choose **Nevermind** or the timer ends, Present sends the phone to Home. The next time you open a selected app, the reminder appears again.

The web version at the repository’s Pages URL is only a preview; it cannot watch or close other phone apps. This native Android project provides the actual app-switch reminder behavior. iPhone needs a separate Screen Time based app and is not supported by this APK.
