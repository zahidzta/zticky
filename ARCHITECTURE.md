# Zticky Architecture

Zticky is an offline-first **Kotlin Multiplatform (KMP)** productivity application that lets users render customizable sticky notes directly onto device wallpapers and interactive home-screen widgets, with automatic daily and event-driven synchronization against the device calendar.

This document describes the module layout, persistence schema, rendering engines, background scheduling, and extension points (including how to contribute to the iOS target).

---

## 1. High-Level Module Architecture

The Gradle workspace (`settings.gradle.kts`) contains three modules plus the Xcode wrapper project:

```mermaid
flowchart TD
    androidApp[":androidApp\nCompose UI · Glance Widgets · Wallpaper Engine · WorkManager"]
    sharedLogic[":sharedLogic\nKMP Room v5 DB · Entities · DAOs · NotesRepository"]
    sharedUI[":sharedUI\nCompose Multiplatform UI placeholder"]
    iosApp["iosApp\nSwiftUI shell (links SharedLogic framework)"]

    androidApp --> sharedUI
    androidApp --> sharedLogic
    sharedUI --> sharedLogic
    iosApp -.->|links static framework| sharedLogic
```

| Module / Directory | Target(s) | Current Role |
|---|---|---|
| `:sharedLogic` | `androidLibrary`, `iosArm64`, `iosSimulatorArm64` (`SharedLogic` static framework) | Cross-platform Room v5 database, SQLite bundled driver, entities, DAOs, and `NotesRepository`. |
| `:androidApp` | Android (`minSdk 24`, `targetSdk 36`, `compileSdk 36`) | Full production Android app: Jetpack Compose UI, Navigation, `AppContainer` DI, Canvas wallpaper generator, Jetpack Glance widgets, `CalendarReader`, WorkManager sync, and `en`/`es` localization. |
| `:sharedUI` | `androidLibrary` | Starter Compose Multiplatform module (`App.kt`). Prepared for future UI sharing; currently all Zticky screens live in `:androidApp`. |
| `iosApp` | iOS (SwiftUI) | Starter Xcode project importing `SharedLogic`. Prepared for community iOS implementation. |

---

## 2. Persistence & Data Layer (`:sharedLogic`)

All persistent note data is stored offline in a local SQLite database (`zticky.db`) managed by **AndroidX Room (`2.7.1`)** with `BundledSQLiteDriver` (`sharedLogic/src/commonMain/kotlin/org/zahidzta/project/data/local/`).

### Schema (`AppDatabase`, Version 5)

- **`notes` (`NoteEntity`)**
  - Columns: `id` (PK), `title`, `type` (`WALLPAPER` | `WIDGET`), `created_at`, `font_family`, `text_size`, `background_id`, `wallpaper_position` (`LOCK_SCREEN` | `HOME_SCREEN` | `BOTH`), `widget_content_type` (`LISTA` | `CHECKLIST`), `calendar_connected`, `sticky_note_position` (9-point 3×3 grid `StickyNotePosition`), `page_background_color`, `note_color`, `text_color`, `note_style` (`NoteStyle`).
  - Indices: `(type, created_at)` and `(calendar_connected)`.
- **`task_items` (`TaskItemEntity`)**
  - Columns: `id` (PK), `note_id` (FK → `notes.id`, `ON DELETE CASCADE`), `text`, `order_index`, `is_completed`, `is_from_calendar`.
  - Index: `(note_id, order_index)`.
- **Migrations**: `MIGRATION_2_3` (composite indices), `MIGRATION_3_4` (adds explicit ARGB color columns + `note_style` migrating legacy `background_id` presets), `MIGRATION_4_5` (adds `is_from_calendar` flag on tasks).

### Visual & Placement Enums

- **`NoteStyle` (9 geometric styles)**: `CLASSIC`, `ROUNDED`, `FOLDED`, `TAPED`, `PINNED`, `HEADER_CARD`, `LINED`, `OUTLINED`, `SQUARE`.
- **`StickyNotePosition` (3×3 screen placement grid)**: `TOP_LEFT`, `TOP_CENTER`, `TOP_RIGHT`, `CENTER_LEFT`, `CENTER`, `CENTER_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_CENTER`, `BOTTOM_RIGHT`.

### Repository & Expect/Actual Builders

- `DatabaseBuilder.android.kt` and `DatabaseBuilder.ios.kt` provide platform-specific `RoomDatabase.Builder<AppDatabase>` implementations wired with `BundledSQLiteDriver()` and `Dispatchers.IO`.
- `NotesRepository` exposes reactive `Flow` queries and wraps atomic DAO transactions (`NoteDao.saveNoteWithTasks`, `TaskItemDao.replaceTasksForNote`, `TaskItemDao.toggleAndGetCompleted`).

---

## 3. Android App Architecture (`:androidApp`)

### Dependency Injection & Entry Point

Zticky uses lightweight manual constructor injection without a DI framework:

- `ZtickyApp` (`Application.kt`) initializes `AppContainer` and schedules the daily midnight wallpaper/widget refresh (`DailyRefreshScheduler.scheduleDailyRefresh`).
- `AppContainer` (`AppContainer.kt`) lazily constructs `AppDatabase`, `NotesRepository`, `WallpaperApplier`, `ActiveWallpaperPreferences`, `CalendarReader`, `WidgetPinner`, and `ThemePreferences`.
- `MainActivity` (`MainActivity.kt`) renders edge-to-edge Compose UI, resolves widget click deep links (`zticky://widget/{noteId}` / `EXTRA_WIDGET_NOTE_ID`), and triggers a best-effort foreground calendar sync in `onStart()` whenever `READ_CALENDAR` is granted.

### Navigation & State Management

`AppNavGraph` (`ui/navigation/`) manages four destinations:

1. `dashboard` (`DashboardScreen`) — Swipeable `HorizontalPager` with **Wallpaper** and **Widgets** tabs, 2-column styled preview grid, delete confirmation modal, quick `Set` CTA, and `+ New` pill FAB.
2. `wallpaper_form?noteId={noteId}` (`WallpaperFormScreen`) — Editor for wallpaper sticky notes, live scaled preview, font/size controls, 9 styles, 2D HSV/Hex color pickers, 3×3 position selector, target screen (`Lock` / `Home` / `Both`), and full-screen confirmation preview dialog.
3. `widget_form?noteId={noteId}` (`WidgetFormScreen`) — Editor for Glance widgets supporting **List** and interactive **Checklist** modes (including simultaneous Calendar sync + manual tasks), transparent page background support, and home-screen widget pinning.
4. `settings` (`SettingsScreen`) — App language (`System` / `Español` / `English`), theme (`Dark` / `Light` / `System`), Developer & Open-Source info dialog, and app version.

ViewModels follow Unidirectional Data Flow (UDF) exposing immutable `StateFlow` UI state alongside `mutableStateListOf<TaskUiItem>` for reorderable task editing.

### Design System & Localization

- **Theme (`ui/theme/`)**: Flat, high-contrast "technical" design with 1dp hairline borders, 2dp active borders, zero elevation, `#2F6FEE` royal blue accent, `#0B0B0F` dark background / `#1C1C22` cards (or `#FFFFFF` / `#F5F5F7` in light mode), persisted via DataStore (`theme_prefs`).
- **Color Picker (`ColorPickerDialog.kt`)**: Custom 2D HSV saturation/value canvas, hue bar, live hex input (`#RRGGBB` / `#AARRGGBB`), optional transparency toggle, and 17 quick swatches.
- **Localization (`LanguageManager.kt`)**: Uses `AppCompatDelegate.setApplicationLocales` backed by `values/strings.xml` (English), `values-es/strings.xml` (Spanish), and `xml/locales_config.xml`. Also constructs locale-aware `Context` wrappers so background `WallpaperGenerator` and Glance widget updates render localized empty/overflow strings accurately.

---

## 4. Wallpaper Rendering Engine (`wallpaper/`)

```mermaid
flowchart LR
    Note["NoteEntity + Tasks"] --> Gen["WallpaperGenerator\n(Canvas ARGB_8888)"]
    Metrics["WindowManager\nDisplay Metrics"] --> Gen
    Gen --> Bitmap["Full-Screen Bitmap"]
    Bitmap --> Applier["WallpaperApplier\n(WallpaperManager.setBitmap)"]
    Applier --> Prefs["ActiveWallpaperPreferences\n(active_wallpaper_note_id)"]
```

1. **`WallpaperGenerator`**: Reads exact physical display dimensions (`WindowManager.currentWindowMetrics` on API 30+), fills the canvas with `pageBackgroundColor`, computes sticky-note bounds (`55%` screen width × `1.15` aspect ratio) placed according to `StickyNotePosition`, and draws style-specific geometry:
   - Subtle rotation (`FOLDED`: `-6°`, `TAPED`: `-2°`, `PINNED`: `+1.5°`).
   - Drop shadow, folded bottom-right triangle, translucent tape strip, `#E56B6B` pushpin, header tint band, or horizontal ruled notebook lines.
   - Clipped title + bullet list with automatic `"+N more"` overflow indicator when tasks exceed note height.
2. **`WallpaperApplier`**: Applies the generated bitmap via `WallpaperManager.setBitmap` targeting `FLAG_LOCK`, `FLAG_SYSTEM`, or both.
3. **`ActiveWallpaperPreferences`**: Stores `active_wallpaper_note_id` in DataStore so background calendar sync only regenerates the currently applied wallpaper.

---

## 5. Home-Screen Widget Engine (`widget/`)

Zticky uses **Jetpack Glance (`1.1.0`)** with `SizeMode.Exact`:

- **`WidgetShapeBitmapRenderer`**: Draws the selected `NoteStyle` background onto a scaled `Bitmap` (bounded to `380px` max side to keep RemoteViews memory safe) behind Glance text and list rows.
- **`WidgetContentSync`**: Serializes note title, tasks (with v2 escaping), colors, typography, and per-task completion states (`task_completed_<id>`) into `PreferencesGlanceStateDefinition`.
- **`ZtickyWidget` & `ToggleTaskAction`**: Renders either bulleted items (`LISTA`) or interactive Glance `CheckBox` rows (`CHECKLIST`). Tapping a checkbox triggers `ToggleTaskAction`, which toggles the completion state atomically in Room (`toggleAndGetCompleted`) and immediately syncs all pinned widget instances sharing that `noteId`. Tapping the note body deep-links directly to `WidgetFormScreen`.
- **`WidgetPinner` & `WidgetPinResultReceiver`**: Invokes `AppWidgetManager.requestPinAppWidget` (API 26+) and binds the newly allocated `appWidgetId` to the saved `noteId` on confirmation.

---

## 6. Calendar Sync & Background Automation (`calendar/` & `work/`)

```mermaid
flowchart TD
    Daily["DailyRefreshWorker\n(24h aligned at 00:05)"] --> Coord
    Observer["CalendarObserverWorker\n(ContentUriTrigger on Events)"] --> Coord
    Foreground["MainActivity.onStart()\n(foreground resume)"] --> Coord

    Coord["CalendarSyncCoordinator\n(Mutex-guarded merge)"] --> Reader["CalendarReader\n(CalendarContract.Instances)"]
    Coord --> Repo["NotesRepository\n(preserve manual + completion)"]
    Coord -->|tasks changed| Wall["Regenerate Active Wallpaper"]
    Coord -->|tasks changed| Wid["Update Glance Widgets"]
```

- **`CalendarReader`**: Queries `CalendarContract.Instances` for today's non-canceled events across visible calendars, properly normalizing local timed events, zero-duration events, multi-day spans, and UTC all-day midnight boundaries.
- **`CalendarSyncCoordinator`**: Uses a `Mutex` to serialize concurrent sync requests. For every note with `isCalendarConnected = true`, it preserves manual tasks (`isFromCalendar = false`), merges deduplicated today's calendar events, retains existing checklist `isCompleted` states by matching task text, and triggers wallpaper/widget re-rendering **only when the task list actually changed**.
- **Schedulers**:
  - `DailyRefreshScheduler` schedules a unique periodic `DailyRefreshWorker` aligned to `00:05` local time so multi-day/new-day notes stay current every morning.
  - `CalendarObserverScheduler` registers a reactive `ContentUriTrigger` on `CalendarContract.Events.CONTENT_URI` (5s–30s debounce) only while `READ_CALENDAR` is granted and at least one note is calendar-connected.

---

## 7. Testing & Verification

Unit tests live in `:androidApp` (`src/test/`) and `:sharedLogic` (`src/commonTest/`):

- `CalendarReaderTest`: SQL selection null-guards and timed/all-day/multi-day UTC time-window filtering.
- `ColorPickerUtilsTest`: Transparency, hex parsing/formatting, and HSV conversion round-trips.
- `WidgetContentSyncTest`: v2 escaped task serialization and legacy v1 fallback decoding.
- `WidgetLayoutMetricsTest`: `380px` bitmap scaling bounds and padding clearance for rotated/folded styles.
- `CalendarSyncCoordinatorTest`: Change-detection logic and manual/calendar merge preserving completion state.
- `ConvertersTest` & `NotesRepositoryTest`: Room enum converters and atomic repository transactions against an in-memory fake database.

Run all unit tests and build the Android APK from the repository root:

```bash
# Run Android + sharedLogic + sharedUI unit tests
./gradlew :androidApp:testDebugUnitTest :sharedLogic:testAndroidHostTest :sharedUI:testAndroidHostTest

# Build debug APK
./gradlew :androidApp:assembleDebug
```

---

## 8. Contributing & iOS Roadmap

Android is feature-complete and distributed via GitHub Releases. **iOS support is open for collaboration!**

### What is already ready for iOS
- `:sharedLogic` already compiles for `iosArm64` and `iosSimulatorArm64` (`SharedLogic` static framework), including `AppDatabase` (Room + `BundledSQLiteDriver`), entities, DAOs, and `NotesRepository`.
- `iosApp/` already imports `SharedLogic`.

### What needs to be built for iOS
1. **UI Layer**: Build native SwiftUI views inside `iosApp/` (or expand `:sharedUI` with iOS targets and Compose Multiplatform UI) matching Zticky's design tokens (`#0B0B0F`, `#1C1C22`, `#2F6FEE`, 9 `NoteStyle` variants, `en`/`es` strings).
2. **Home & Lock Screen Widgets**: Implement **WidgetKit** extensions backed by an App Group SQLite container so `SharedLogic` data is shared with widgets, including interactive `AppIntent` checklist toggles on iOS 17+.
3. **Calendar Integration**: Implement an `EventKit` (`EKEventStore`) reader equivalent to `CalendarReader.kt` and background refresh via `BGAppRefreshTask`.
4. **Wallpaper Export / Automation**: Render `CoreGraphics` sticky-note wallpaper images and provide Save-to-Photos / Apple Shortcuts integration (since iOS restricts silent programmatic wallpaper replacement without Shortcuts).

If you'd like to help bring Zticky to iOS or improve Android features, open an issue or pull request at [github.com/zahidzta/zticky](https://github.com/zahidzta/zticky).
