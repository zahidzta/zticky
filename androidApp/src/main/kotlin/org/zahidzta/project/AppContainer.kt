package org.zahidzta.project

import android.content.Context
import org.zahidzta.project.calendar.CalendarReader
import org.zahidzta.project.data.local.getDatabaseBuilder
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.wallpaper.ActiveWallpaperPreferences
import org.zahidzta.project.wallpaper.WallpaperApplier
import org.zahidzta.project.widget.WidgetPinner
import org.zahidzta.project.ui.theme.ThemePreferences

class AppContainer(context: Context) {
    private val database = getDatabaseBuilder(context).build()

    val notesRepository: NotesRepository by lazy {
        NotesRepository(database.noteDao(), database.taskItemDao())
    }

    val wallpaperApplier: WallpaperApplier by lazy {
        WallpaperApplier(context.applicationContext)
    }

    val activeWallpaperPreferences: ActiveWallpaperPreferences by lazy {
        ActiveWallpaperPreferences(context.applicationContext)
    }

    val calendarReader: CalendarReader by lazy {
        CalendarReader(context.applicationContext)
    }

    val widgetPinner: WidgetPinner by lazy {
        WidgetPinner(context.applicationContext)
    }

    val themePreferences: ThemePreferences by lazy {
        ThemePreferences(context.applicationContext)
    }
}