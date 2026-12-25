# Present for Android

Present is a small Android app that shows a mindful pause when you open apps you choose. It is designed around the reference screen: **Nevermind** returns to Home; **Open for 5 min** dismisses the reminder and returns you to Home when the five minutes end.

## Install on your Android phone

1. Download **Present-Android.apk** from [the latest GitHub release](https://github.com/sivakumar-nvs/present-mindful-app/releases/latest).
2. Open the downloaded APK and follow Android’s install prompt. If Android asks, allow your browser or Files app to install this APK.
3. Open **Present**, tap **Enable reminders**, then turn on **Present app reminders** in Android Accessibility settings.
4. Return to Present and choose the apps you want it to watch.

Present uses an Android Accessibility service to notice which app is in the foreground, then displays a reminder only for apps you selected. Its service is configured without access to window contents. Present does not read messages, passwords, or screen text, and does not transmit app activity. You can turn the service off in Android Accessibility settings at any time. The app has no Internet, contacts, storage, or location permission.

The APK is built from this public source repository in GitHub Actions. Its SHA-256 digest is listed on the release page. This direct-download build is not distributed through Google Play, so Android may show a Play Protect warning. Do not bypass or disable Play Protect. If Play Protect blocks the install, stop there and wait for a Google Play distributed version; the warning cannot be safely cleared just by changing the app screen or signing an APK.

Android does not allow one app to force-stop another app. When you choose **Nevermind** or the timer ends, Present sends the phone to Home. The next time you open a selected app, the reminder appears again.

The web version at the repository’s Pages URL is only a preview; it cannot watch or close other phone apps. This native Android project provides the actual app-switch reminder behavior. iPhone needs a separate Screen Time based app and is not supported by this APK.
