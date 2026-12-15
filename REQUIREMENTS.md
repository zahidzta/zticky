# Zticky - Project Requirements & Specifications

**Author / Developer:** Zahid
**Platform:** Android (Built via Kotlin Multiplatform - KMP)
**UI Framework:** Jetpack Compose
**Design System:** Material Design 3 (Strict Dark Mode)

---

## 1. App Description
Zticky is a productivity application designed to ensure users never ignore their daily tasks or schedules. It allows users to create highly customizable, aesthetic "post-it" notes and place them directly onto their device's wallpaper or pin them as home screen widgets. By integrating with the device's native calendar, the app can automatically update the user's background daily with their schedule and essential tasks.

## 2. Core Technical Requirements
*   **Local Database:** Offline-first storage using KMP-compatible **Room Database** to save notes, tasks, and visual preferences.
*   **Wallpaper Integration:** Programmatic generation of Bitmaps using Android `Canvas`, applied via the native `WallpaperManager`.
*   **Widget Integration:** Native Android home screen widgets built using **Jetpack Glance** and pinned via `AppWidgetManager.requestPinAppWidget`.
*   **Calendar Syncing:** Secure integration with the Android Calendar Provider API. Requires explicit `READ_CALENDAR` permission requested contextually with a rationale UI.
*   **Background Automation:** Silent, automatic daily wallpaper updates executed via **WorkManager** to refresh calendar data at the start of a new day.

---

## 3. Screen Architecture (Total: 4 Screens + 1 Dialog)

The app consists of 4 primary screens and 1 reusable modal dialog.

### Screen 1: Main Dashboard (Notas)
*   **Purpose:** The central hub where the user views and manages their saved creations.
*   **Layout & Features:**
    *   Top App Bar with the title "Notas" and a gear icon leading to Settings.
    *   Two main navigation tabs: **Wallpaper** and **Widgets**.
    *   A vertically scrolling list of cards representing saved items.
    *   Each card displays the item's title, a preview icon, and action buttons: **Edit** (pencil), **Delete** (trash), and **Set** (to actively apply the wallpaper or pin the widget).
    *   A prominent primary Floating Action Button (FAB) at the bottom right with a "+" icon to create a new item.

### Screen 2: Wallpaper Form
*   **Purpose:** The creation and editing engine for wallpaper-based notes.
*   **Layout & Features:**
    *   Top App Bar with a back arrow and title "Wallpaper".
    *   **Calendar Action:** A prominent "Conectar con calendario" button. When activated, it automatically fetches today's calendar data.
    *   **Content Inputs:** A title field and a dynamic, reorderable list of text fields for individual tasks (with an "+ Agregar elemento" button).
    *   **Styling Controls:**
        *   Dropdown for typography selection (Fuentes).
        *   Slider or input for text size (Tamaño).
        *   Horizontally scrolling preview cards to select background textures and colors.
    *   **Placement Options:** A toggle to set the wallpaper on the Lock screen, Main screen, or Both.
    *   **Primary Action:** A fixed "Establecer fondo" button at the bottom to generate and apply the wallpaper.

### Screen 3: Widget Form
*   **Purpose:** The creation and editing engine for home screen widgets.
*   **Layout & Features:**
    *   Top App Bar with a back arrow and title "Widget".
    *   **Calendar Action:** "Conectar con calendario" button.
    *   **Content Type Toggle:** A segmented button allowing the user to choose between a standard **Lista** (List) or an interactive **Checklist**. *(Logic rule: If the calendar is connected, the Checklist option is disabled).*
    *   **Content Inputs:** Title field and dynamic list of tasks.
    *   **Styling Controls:** Font and visual style selectors matching the wallpaper form.
    *   **Primary Action:** A fixed "Crear widget" button that triggers the native Android prompt to pin the widget to the home screen.

### Screen 4: Settings (Ajustes)
*   **Purpose:** Global application preferences and metadata.
*   **Layout & Features:**
    *   A simple, clean list interface.
    *   **Idioma:** Language selection toggle.
    *   **Tema:** Theme selector (defaults to Oscuro / Dark Mode).
    *   **Info. desarrollador:** Developer credits and contact information.
    *   **Versión:** Current build number of the application.

### Reusable Modal: Delete Confirmation Dialog
*   **Purpose:** A safety mechanism to prevent accidental data loss.
*   **Layout & Features:**
    *   A dimmed overlay covering the active screen.
    *   A centered Material Design card titled "Eliminar elemento".
    *   Warning text: "¿Estás seguro de que deseas eliminar este elemento? Esta acción no se puede deshacer."
    *   Two action buttons: **Cancelar** (dismisses the dialog) and **Eliminar** (deletes the item from the Room database).