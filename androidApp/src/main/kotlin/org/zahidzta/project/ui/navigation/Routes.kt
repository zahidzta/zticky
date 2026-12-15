package org.zahidzta.project.ui.navigation

sealed class Routes(val route: String) {
    data object Dashboard : Routes("dashboard")
    data object Settings : Routes("settings")

    data object WallpaperForm : Routes("wallpaper_form?noteId={noteId}") {
        fun createRoute(noteId: Long? = null) = "wallpaper_form?noteId=${noteId ?: -1}"
    }

    data object WidgetForm : Routes("widget_form?noteId={noteId}") {
        fun createRoute(noteId: Long? = null) = "widget_form?noteId=${noteId ?: -1}"
    }
}