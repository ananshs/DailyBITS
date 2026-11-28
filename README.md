# Daily Bits

An offline-first Android learning log with a light Game Boy-inspired pixel palette.

## Features
- Capture short notes during the day.
- Daily reminder defaults to 21:30 (24-hour clock); change it in Settings.
- Combined review queue: today's notes plus all unresolved notes from previous days.
- Mark a note `GOT IT` to archive it as remembered, or `AGAIN` to keep it in the next review.
- History grouped by the date each note was created.
- All note data is stored locally in Room/SQLite. No network permission or backend.

## Build
Open this folder in Android Studio (Hedgehog or newer). If Android Studio asks for a Gradle distribution, use Gradle 8.9. Allow sync, then choose:
**Build > Build Bundle(s) / APK(s) > Build APK(s)**.

The APK is normally produced at `app/build/outputs/apk/debug/app-debug.apk`.

Requirements: JDK 17, Android SDK Platform 35, Android Gradle Plugin 8.7.3.

## Notes
- Android 13+ asks for notification permission on first launch.
- Reminder uses an inexact idle-friendly alarm for reliability without requiring special exact-alarm access. Android may defer it slightly under battery restrictions.
- The scheduled reminder is re-armed after it fires and after device reboot/time-zone changes.
