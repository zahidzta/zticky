package org.zahidzta.project.ui.wallpaperform

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.zahidzta.project.calendar.CalendarReader
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.wallpaper.ActiveWallpaperPreferences
import org.zahidzta.project.wallpaper.WallpaperApplier

class WallpaperFormViewModelFactory(
    private val repository: NotesRepository,
    private val wallpaperApplier: WallpaperApplier,
    private val activeWallpaperPreferences: ActiveWallpaperPreferences,
    private val calendarReader: CalendarReader,
    private val appContext: Context,
    private val noteId: Long?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return WallpaperFormViewModel(
            repository = repository,
            wallpaperApplier = wallpaperApplier,
            activeWallpaperPreferences = activeWallpaperPreferences,
            calendarReader = calendarReader,
            appContext = appContext,
            noteId = noteId
        ) as T
    }
}
