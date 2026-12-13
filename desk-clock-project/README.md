# Desk Dashboard

A small native Android dashboard for an old landscape tablet. It targets Android 4.4/API 19 and uses only platform widgets and `SharedPreferences`, so it stays light on a 512 MB device.

## Current features

- Landscape dashboard with large date and 24-hour clock
- Today view with next item, pending work, and simple routines
- Add/remove work and chores such as drawings, laundry, or deadlines
- Add timetable entries
- Add exam datesheets
- Offline local storage; no account or database required
- Screen stays awake while the dashboard is open

## Open and install

Open the folder in an Android Studio version that supports the Android Gradle Plugin 3.2.1. Install Android SDK 28 for the build and enable USB debugging on the tablet. Build the debug APK, copy it to the tablet, and install it with the package installer.

The weather provider, alarm scheduling, and optional “set city” screen are intentionally left as the next layer: older Android 4.4 devices often have TLS problems with modern weather APIs, so those should be chosen with the tablet’s connectivity in mind.
