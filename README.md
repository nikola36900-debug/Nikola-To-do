# Nikola To-Do

**Made by P.SARKAR**

An offline-first native Android to-do list app built with Kotlin, Jetpack Compose, Material 3, and local SQLite persistence.

## Download APK

- **[Nikola-To-Do-v1.2.0.apk](./Nikola-To-Do-v1.2.0.apk)** (`v1.2.0` Release, `com.psarkar.nikolatodo`, 6.68 MB, Android 7.0+ / API 24+)
- **[Nikola-To-Do-v1.2.0-debug.apk](./Nikola-To-Do-v1.2.0-debug.apk)** (`v1.2.0` Debug build, 9.78 MB)

Tap the APK link above on GitHub (using **View raw** / **Download**) to download and install it directly on your Android phone.

## Features

- **1-Second Opening Animation:** Instant launch screen displaying the app icon, **Nikola To-Do**, and **MADE BY P.SARKAR**.
- **Apple-Inspired Bento & Floating Dock UI:** Light (default) and Dark monochrome themes, progress ring card, focus vertical bar summary, floating pill navigation bar, and circular `+` action button.
- **Custom Gallery Background:** Pick any wallpaper from your phone gallery with adjustable readability overlay and reset option.
- **Task Management:** Create, edit, delete, search, and sort tasks by due date or creation time, with `High` / `Normal` / `Low` priorities and haptic completion feedback.
- **Timestamps & Lifecycle:** Saves and displays creation time and completion time; clearing completion time automatically if a task is marked incomplete again.
- **Offline Reminders & Notifications:** Quick presets (`In 1 hour`, `Tonight 8 PM`, `Tomorrow 9 AM`) or custom date/time pickers, `AlarmManager` scheduling that works when the app is closed, boot rescheduling, and Android 12+/13+ permission guidance.

## Build from Source

Open in Android Studio or build with Gradle (`JDK 17` / `JDK 21`, `compileSdk 35`, `minSdk 24`):

```bash
gradle testDebugUnitTest assembleDebug
```
