package org.zahidzta.project.ui.dashboard

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.WallpaperPosition
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.ui.settings.LanguageManager
import org.zahidzta.project.wallpaper.ActiveWallpaperPreferences
import org.zahidzta.project.wallpaper.WallpaperApplier
import org.zahidzta.project.widget.WidgetContentSync
import org.zahidzta.project.widget.WidgetPinner
import org.zahidzta.project.work.CalendarObserverScheduler

class NotesViewModel(
    private val repository: NotesRepository,
    private val wallpaperApplier: WallpaperApplier,
    private val activeWallpaperPreferences: ActiveWallpaperPreferences,
    private val widgetPinner: WidgetPinner,
    private val appContext: Context
) : ViewModel() {

    val wallpaperNotes: StateFlow<List<NoteEntity>> =
        repository.getNotesByType(NoteType.WALLPAPER)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val widgetNotes: StateFlow<List<NoteEntity>> =
        repository.getNotesByType(NoteType.WIDGET)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            if (note.type == NoteType.WALLPAPER) {
                activeWallpaperPreferences.clearIfMatches(note.id)
            } else if (note.type == NoteType.WIDGET) {
                WidgetContentSync.clearDeletedNote(appContext, note.id)
            }
            if (note.isCalendarConnected) {
                CalendarObserverScheduler.syncRegistration(appContext)
            }
        }
    }

    data class WallpaperPreviewData(
        val bitmap: Bitmap,
        val note: NoteEntity
    )

    private val _wallpaperPreview = MutableStateFlow<WallpaperPreviewData?>(null)
    val wallpaperPreview: StateFlow<WallpaperPreviewData?> = _wallpaperPreview.asStateFlow()

    fun requestSetWallpaper(note: NoteEntity) {
        viewModelScope.launch {
            try {
                val taskTexts = repository.getTasksForNoteOnce(note.id).map { it.text }
                val bitmap = wallpaperApplier.generatePreview(
                    title = note.title,
                    tasks = taskTexts,
                    fontFamily = note.fontFamily,
                    textSizeSp = note.textSize,
                    stickyNotePosition = note.stickyNotePosition,
                    pageBackgroundColor = note.pageBackgroundColor,
                    noteColor = note.noteColor,
                    textColor = note.textColor,
                    noteStyle = note.noteStyle
                )
                _wallpaperPreview.value = WallpaperPreviewData(bitmap, note)
            } catch (e: Exception) {
                _statusMessage.value = LanguageManager.getLocalizedString(
                    appContext,
                    R.string.status_wallpaper_preview_error,
                    e.localizedMessage ?: e.javaClass.simpleName
                )
            }
        }
    }

    fun confirmSetWallpaper() {
        val preview = _wallpaperPreview.value ?: return
        viewModelScope.launch {
            try {
                wallpaperApplier.apply(
                    preview.bitmap,
                    preview.note.wallpaperPosition ?: WallpaperPosition.HOME_SCREEN
                )
                activeWallpaperPreferences.setActiveWallpaperNoteId(preview.note.id)
                _statusMessage.value = LanguageManager.getLocalizedString(appContext, R.string.status_wallpaper_applied)
            } catch (e: Exception) {
                _statusMessage.value = LanguageManager.getLocalizedString(
                    appContext,
                    R.string.status_wallpaper_apply_error,
                    e.localizedMessage ?: e.javaClass.simpleName
                )
            } finally {
                _wallpaperPreview.value = null
            }
        }
    }

    fun cancelWallpaperPreview() {
        _wallpaperPreview.value = null
    }

    fun requestPinWidget(note: NoteEntity) {
        val pinRequested = widgetPinner.requestPin(note.id)
        _statusMessage.value = if (pinRequested) {
            LanguageManager.getLocalizedString(appContext, R.string.status_widget_pin_requested)
        } else {
            LanguageManager.getLocalizedString(appContext, R.string.status_widget_pin_unsupported)
        }
    }

    fun getTasksForNote(noteId: Long) = repository.getTasksForNote(noteId)

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        _wallpaperPreview.value = null
    }
}
