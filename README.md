<div align="center">

<img src="./assets/logo-on-off.png" alt="Nikola To-Do Logo" width="110" style="border-radius: 24px;" />

# NIKOLA TO-DO

**A calm, offline-first Android to-do list app crafted with Apple-inspired minimalism.**  
*Made by **P.SARKAR***

<p>
  <a href="https://nikola-to-do.vercel.app/">
    <img src="https://img.shields.io/badge/Download_Website-nikola--to--do.vercel.app-7A1212?style=for-the-badge&logo=vercel&logoColor=white" alt="Download Website" />
  </a>
  <img src="https://img.shields.io/badge/Version-1.2.0-111111?style=for-the-badge" alt="Version 1.2.0" />
  <img src="https://img.shields.io/badge/Android-7.0%2B_(API_24)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/100%25-Offline_%26_Private-0E2E38?style=for-the-badge" alt="Offline & Private" />
</p>

### 🌐 Official Download Website: **[https://nikola-to-do.vercel.app/](https://nikola-to-do.vercel.app/)**

</div>

---

## Download APK

Visit **[https://nikola-to-do.vercel.app/](https://nikola-to-do.vercel.app/)** on your Android phone for the easiest one-tap download experience, or grab the APK files directly below:

| Build | Package ID | Version | Size | Download |
| :--- | :--- | :--- | :--- | :--- |
| **Release APK (Recommended)** | `com.psarkar.nikolatodo` | `1.2.0` (`v2` + `v3` signed) | `6.68 MB` | [Download `Nikola-To-Do-v1.2.0.apk`](./Nikola-To-Do-v1.2.0.apk) |
| **Debug APK (Developer)** | `com.psarkar.nikolatodo` | `1.2.0` | `9.78 MB` | [Download `Nikola-To-Do-v1.2.0-debug.apk`](./Nikola-To-Do-v1.2.0-debug.apk) |

> **How to install on Android:** Download `Nikola-To-Do-v1.2.0.apk`, tap it in your **Files / Downloads** app, allow **Install from this source** if prompted, and tap **Install**. No account or internet connection needed.

---

## App Preview

<div align="center">
<table>
  <tr>
    <td align="center"><b>Apple Light (Default)</b></td>
    <td align="center"><b>Dark Showcase</b></td>
  </tr>
  <tr>
    <td align="center"><img src="./assets/screen-light.png" alt="Nikola To-Do Apple Light Theme" width="260" /></td>
    <td align="center"><img src="./assets/screen-dark.png" alt="Nikola To-Do Dark Mode" width="260" /></td>
  </tr>
</table>
</div>

---

## Features

### ✦ Task Management & Timestamps
- **Create, Edit & Delete:** Add tasks with a required title, optional multi-line notes, and **High / Normal / Low** priority levels.
- **Accurate Task Lifecycle:** Automatically records and displays each task's **creation date & time** and **completion date & time**.
- **Smart Re-open Behavior:** Marking a completed task incomplete again clears its completion timestamp; completing it later saves a fresh timestamp.
- **Clear Completed:** Clean up finished tasks in one tap from the **Done** tab with a confirmation dialog.

### ✦ Offline Reminders & Alarms
- **Quick Presets & Custom Pickers:** Set reminders in one tap (**In 1 hour**, **Tonight 8 PM**, **Tomorrow 9 AM**) or pick any custom date and time.
- **Works When Closed:** Uses `AlarmManager` (`setExactAndAllowWhileIdle` with safe fallback) to fire notifications on time even when the app is closed.
- **Notification Actions & Reboot Recovery:** Mark tasks complete directly from the notification (**Mark Done**), and automatically reschedule pending reminders after device restarts (`BOOT_COMPLETED`).
- **Permission Guidance:** Requests `POST_NOTIFICATIONS` on Android 13+ when scheduling reminders and provides clear Android Settings shortcuts if notifications or exact alarms are disabled.

### ✦ Apple-Inspired UI & Personalization
- **1-Second Opening Animation:** Snappy 1-second launch splash displaying the **ON/OFF** emblem, **Nikola To-Do**, and **MADE BY P.SARKAR** with zero artificial delay.
- **Bento Overview Cards:** Live **Progress** card with an animated circular completion ring and a **Focus** card with active/overdue/due-today summary bars.
- **Floating Pill Dock:** Capsule bottom navigation (**Active**, **Done**, **Theme**) paired with a floating circular **`+`** button.
- **Search, Sort & Overdue Indicators:** Instant search across titles, notes, and priorities; sort by **Due date** or **Creation time**; unmistakable `OVERDUE` indicators; and tactile haptic feedback.
- **Gallery Background & Themes:** Switch between **Apple Light**, **Apple Dark**, and **System** modes, or pick any photo from your phone gallery with an adjustable readability overlay slider.

---

## Tech Stack

- **Language:** Kotlin (`JVM 17`)
- **UI:** Jetpack Compose + Material 3 (`compileSdk 35`, `targetSdk 35`, `minSdk 24`)
- **Persistence:** Native Android `SQLiteOpenHelper` (`simple_todo.db`) + `SharedPreferences`
- **Scheduling & Notifications:** `AlarmManager`, `NotificationCompat`, `BroadcastReceiver`
- **Website:** Static HTML5 / CSS3 deployed at [nikola-to-do.vercel.app](https://nikola-to-do.vercel.app/)

---

## Build from Source

Clone the repository and open it in Android Studio, or build from the command line (`JDK 17` or `JDK 21` + Android SDK 35):

```bash
git clone https://github.com/nikola36900-debug/Nikola-To-do.git
cd Nikola-To-do
gradle testDebugUnitTest assembleDebug
```

---

<div align="center">
  <sub>Built by <b>P.SARKAR</b> &bull; 100% Offline &bull; Zero Ads &bull; Zero Tracking</sub>
</div>
