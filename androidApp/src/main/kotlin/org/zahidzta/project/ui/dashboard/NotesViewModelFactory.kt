package org.zahidzta.project.ui.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.wallpaper.ActiveWallpaperPreferences
import org.zahidzta.project.wallpaper.WallpaperApplier
import org.zahidzta.project.widget.WidgetPinner

class NotesViewModelFactory(
    private val repository: NotesRepository,
    private val wallpaperApplier: WallpaperApplier,
    private val activeWallpaperPreferences: ActiveWallpaperPreferences,
    private val widgetPinner: WidgetPinner,
    private val appContext: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NotesViewModel(
            repository = repository,
            wallpaperApplier = wallpaperApplier,
            activeWallpaperPreferences = activeWallpaperPreferences,
            widgetPinner = widgetPinner,
            appContext = appContext
        ) as T
    }
}
