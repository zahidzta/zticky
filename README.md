<div align="center">
  <img src="docs/assets/logo.png" alt="Zticky logo" width="112" />
  <h1>Zticky</h1>
  <p><strong>Offline-first sticky notes for your Android lock screen, home wallpaper, and interactive widgets — synced with your calendar.</strong></p>

  <p>
    <a href="https://github.com/zahidzta/zticky/releases/latest">
      <img src="https://img.shields.io/github/v/release/zahidzta/zticky?style=flat-square&color=2F6FEE&label=Release" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-2F6FEE?style=flat-square" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square" alt="Kotlin Multiplatform" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-MIT-1C1C22?style=flat-square" alt="MIT License" />
    </a>
    <a href="https://zahidzta.github.io/zticky/">
      <img src="https://img.shields.io/badge/Website-Landing%20Page-2F6FEE?style=flat-square" alt="Landing Page" />
    </a>
  </p>
</div>

---

## Overview

**Zticky** keeps your daily reminders, tasks, and calendar events visible without opening another app. Design custom sticky notes and apply them directly to your **Lock Screen / Home Screen wallpaper**, or pin interactive **Jetpack Glance home-screen widgets** with live checklists.

- **100% Offline & Private** — All notes and tasks stay on-device in a local SQLite database (`Room`). No accounts, no cloud servers, no ads, and no telemetry.
- **Website & Preview** — Explore features, watch the app preview & install walkthrough, and grab the latest APK at **[zahidzta.github.io/zticky](https://zahidzta.github.io/zticky/)**.

---

## Preview

<div align="center">
  <img src="docs/assets/sample.gif" alt="Zticky app preview" width="260" />
</div>

---

## Technical Features

- **Canvas Wallpaper Engine (`WallpaperGenerator` / `WallpaperApplier`)**
  - Renders full-resolution `ARGB_8888` bitmaps sized to the device's physical `WindowManager` display metrics.
  - Supports **Lock Screen**, **Home Screen**, or **Both**, with a **3×3 placement grid** (`StickyNotePosition`) and automatic overflow truncation (`+N more`).
- **Interactive Jetpack Glance Widgets (`ZtickyWidget`)**
  - `SizeMode.Exact` home-screen widgets supporting both **List** and **Checklist** (`CheckBox` + `ToggleTaskAction`) modes.
  - Atomic Room updates sync all pinned widget instances for a note and deep-link directly back into the editor.
- **Automatic Calendar Sync (`CalendarReader` / `CalendarSyncCoordinator`)**
  - Queries `CalendarContract.Instances` for today's events (timed, zero-duration, multi-day, and UTC all-day), merging them with manual tasks while preserving checklist completion state.
  - Refreshes automatically via a **00:05 daily `WorkManager` job**, a reactive `ContentUriTrigger` observer on `CalendarContract.Events.CONTENT_URI`, and foreground resume.
- **9 Geometric Note Styles & 2D HSV Color Picker**
  - Styles: `CLASSIC`, `ROUNDED`, `FOLDED`, `TAPED`, `PINNED`, `HEADER_CARD`, `LINED`, `OUTLINED`, `SQUARE`.
  - Independent color customization for Page Background (including transparent mode for widgets), Note surface, and Ink text using a 2D HSV canvas, hex input, and 17 quick presets.
- **Theme & Localization**
  - **Dark**, **Light**, and **System** theme modes persisted with DataStore.
  - Built-in **English** and **Spanish** localization via `AppCompatDelegate.setApplicationLocales`.

---

## Download & Installation

1. Visit the **[Landing Page](https://zahidzta.github.io/zticky/)** or the **[Latest GitHub Release](https://github.com/zahidzta/zticky/releases/latest)**.
2. Download `zticky-v1.0.0.apk` on your Android device (Android 7.0 / API 24 or higher).
3. Open the downloaded `.apk`, allow **"Install unknown apps"** for your browser or file manager if prompted, and confirm **Install**.

---

## Tech Stack & Project Structure

| Component | Technology |
|---|---|
| Language & KMP | Kotlin `2.4.0`, Kotlin Multiplatform |
| Android UI | Jetpack Compose, Material 3, Navigation Compose |
| Home Widgets | Jetpack Glance (`1.1.0`) |
| Persistence | AndroidX Room (`2.7.1`) + Bundled SQLite (`2.5.0`), DataStore Preferences |
| Background Work | AndroidX WorkManager (`2.11.2`) |
| Build | Gradle, AGP `9.2.1`, KSP `2.3.10` |

```text
zticky/
├── androidApp/     # Android UI, Wallpaper Canvas engine, Glance widgets, Calendar & WorkManager
├── sharedLogic/    # KMP Room v5 database, DAOs, entities & NotesRepository (Android + iOS)
├── sharedUI/       # Compose Multiplatform shared UI starter module
├── iosApp/         # iOS SwiftUI entry point linking SharedLogic
├── docs/           # Bilingual (ES/EN) GitHub Pages landing page & interactive demo
├── ARCHITECTURE.md # Detailed technical architecture & contributor guide
└── LICENSE         # MIT License
```

### Build & Test Commands

```bash
# Run unit tests across Android and shared modules
./gradlew :androidApp:testDebugUnitTest :sharedLogic:testAndroidHostTest :sharedUI:testAndroidHostTest

# Build debug APK
./gradlew :androidApp:assembleDebug

# Build release APK (uses signing properties from local.properties if configured)
./gradlew :androidApp:assembleRelease
```

---

## Platform Availability & Contributing

| Platform | Status | Notes |
|---|---|---|
| **Android** | Available (API 24+) | Full wallpaper, Glance widget, and calendar sync support |
| **iOS** | Open for contributors | `:sharedLogic` already targets `iosArm64` and `iosSimulatorArm64` (`SharedLogic`) |

Contributions are very welcome — especially if you want to help build the **iOS version** (SwiftUI or Compose Multiplatform UI, WidgetKit, and EventKit calendar integration)!

> **Before contributing, please read [`ARCHITECTURE.md`](ARCHITECTURE.md)** to understand the module boundaries, Room schema, synchronization guarantees, and rendering logic.

---

## License

Released under the **[MIT License](LICENSE)** by [@zahidzta](https://github.com/zahidzta).
