package org.zahidzta.project.ui.wallpaperform

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.zahidzta.project.R
import org.zahidzta.project.calendar.CalendarReader
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.StickyNotePosition
import org.zahidzta.project.data.local.entity.TaskItemEntity
import org.zahidzta.project.data.local.entity.WallpaperPosition
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.ui.settings.LanguageManager
import org.zahidzta.project.ui.widgetform.TaskUiItem
import org.zahidzta.project.wallpaper.ActiveWallpaperPreferences
import org.zahidzta.project.wallpaper.WallpaperApplier
import org.zahidzta.project.work.CalendarObserverScheduler

data class WallpaperFormState(
    val title: String = "",
    val fontFamily: String = "Default",
    val textSize: Float = 16f,
    val backgroundId: String = "bg_1",
    val pageBackgroundColor: Long = 0xFF0B0B0FL,
    val noteColor: Long = 0xFF1A1A2EL,
    val textColor: Long = 0xFFF2F2F5L,
    val noteStyle: NoteStyle = NoteStyle.FOLDED,
    val stickyNotePosition: StickyNotePosition = StickyNotePosition.CENTER,
    val position: WallpaperPosition = WallpaperPosition.HOME_SCREEN,
    val isCalendarConnected: Boolean = false,
    val isLoading: Boolean = true,
    val isSaved: Boolean = false,
    val isEditing: Boolean = false,
    val errorMessage: String? = null
)

class WallpaperFormViewModel(
    private val repository: NotesRepository,
    private val wallpaperApplier: WallpaperApplier,
    private val activeWallpaperPreferences: ActiveWallpaperPreferences,
    private val calendarReader: CalendarReader,
    private val appContext: Context,
    private val noteId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(WallpaperFormState())
    val uiState: StateFlow<WallpaperFormState> = _uiState.asStateFlow()

    private val _previewBitmap = MutableStateFlow<Bitmap?>(null)
    val previewBitmap: StateFlow<Bitmap?> = _previewBitmap.asStateFlow()

    private var pendingTasksSnapshot: List<TaskItemEntity> = emptyList()
    private var persistedNoteId: Long = noteId?.takeIf { it != -1L } ?: 0L
    private var originalCreatedAt: Long? = null

    val tasks = mutableStateListOf<TaskUiItem>()

    init {
        if (persistedNoteId != 0L) {
            _uiState.value = _uiState.value.copy(isEditing = true)
            loadExistingNote(persistedNoteId)
        } else {
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    private fun loadExistingNote(id: Long) {
        viewModelScope.launch {
            val note = repository.getNoteById(id)
            if (note != null) {
                originalCreatedAt = note.createdAt
                val loadedTasks = repository.getTasksForNoteOnce(id)
                tasks.clear()
                tasks.addAll(
                    loadedTasks.map {
                        TaskUiItem(
                            text = it.text,
                            completed = it.isCompleted,
                            isFromCalendar = it.isFromCalendar
                        )
                    }
                )
                _uiState.value = _uiState.value.copy(
                    title = note.title,
                    fontFamily = note.fontFamily,
                    textSize = note.textSize,
                    backgroundId = note.backgroundId,
                    pageBackgroundColor = note.pageBackgroundColor,
                    noteColor = note.noteColor,
                    textColor = note.textColor,
                    noteStyle = note.noteStyle,
                    stickyNotePosition = note.stickyNotePosition,
                    position = note.wallpaperPosition ?: WallpaperPosition.HOME_SCREEN,
                    isCalendarConnected = note.isCalendarConnected,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = LanguageManager.getLocalizedString(appContext, R.string.error_note_not_found)
                )
            }
        }
    }

    fun updateTitle(value: String) {
        _uiState.value = _uiState.value.copy(title = value)
    }

    fun updateFontFamily(value: String) {
        _uiState.value = _uiState.value.copy(fontFamily = value)
    }

    fun updateTextSize(value: Float) {
        _uiState.value = _uiState.value.copy(textSize = value)
    }

    fun updateBackground(value: String) {
        _uiState.value = _uiState.value.copy(backgroundId = value)
    }

    fun updatePageBackgroundColor(color: Long) {
        _uiState.value = _uiState.value.copy(pageBackgroundColor = color)
    }

    fun updateNoteColor(color: Long) {
        _uiState.value = _uiState.value.copy(noteColor = color)
    }

    fun updateTextColor(color: Long) {
        _uiState.value = _uiState.value.copy(textColor = color)
    }

    fun updateNoteStyle(style: NoteStyle) {
        _uiState.value = _uiState.value.copy(noteStyle = style)
    }

    fun updatePosition(value: WallpaperPosition) {
        _uiState.value = _uiState.value.copy(position = value)
    }

    fun updateStickyNotePosition(value: StickyNotePosition) {
        _uiState.value = _uiState.value.copy(stickyNotePosition = value)
    }

    fun connectCalendar() {
        viewModelScope.launch {
            try {
                val todayTitles = withContext(Dispatchers.IO) {
                    calendarReader.getTodayEvents().map { it.title }
                }
                val manualTasks = tasks.filter { !it.isFromCalendar && it.text.isNotBlank() }
                val manualKeys = manualTasks.mapTo(HashSet()) { it.text.trim().lowercase() }
                val calendarItems = CalendarReader.distinctTitles(todayTitles)
                    .filter { it.trim().lowercase() !in manualKeys }
                    .map { title -> TaskUiItem(text = title, isFromCalendar = true) }

                tasks.clear()
                tasks.addAll(manualTasks)
                tasks.addAll(calendarItems)

                if (todayTitles.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isCalendarConnected = true,
                        errorMessage = LanguageManager.getLocalizedString(appContext, R.string.calendar_no_events_today)
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isCalendarConnected = true)
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = LanguageManager.getLocalizedString(appContext, R.string.calendar_read_error)
                )
            }
        }
    }

    fun disconnectCalendar() {
        _uiState.value = _uiState.value.copy(isCalendarConnected = false)
    }

    fun addTask() {
        tasks.add(TaskUiItem())
    }

    fun updateTask(index: Int, value: String) {
        if (index in tasks.indices) {
            tasks[index].text = value
            tasks[index].isFromCalendar = false
        }
    }

    fun removeTask(index: Int) {
        if (index in tasks.indices) tasks.removeAt(index)
    }

    fun moveTaskUp(index: Int) {
        if (index > 0) {
            val temp = tasks[index]
            tasks[index] = tasks[index - 1]
            tasks[index - 1] = temp
        }
    }

    fun moveTaskDown(index: Int) {
        if (index < tasks.size - 1) {
            val temp = tasks[index]
            tasks[index] = tasks[index + 1]
            tasks[index + 1] = temp
        }
    }

    fun requestPreview() {
        val currentTasks = tasks
            .filter { it.text.isNotBlank() }
            .mapIndexed { index, item ->
                TaskItemEntity(
                    noteId = 0,
                    text = item.text.trim(),
                    orderIndex = index,
                    isCompleted = item.completed,
                    isFromCalendar = item.isFromCalendar
                )
            }
        val state = _uiState.value
        if (state.title.isBlank() && currentTasks.isEmpty()) {
            _uiState.value = state.copy(
                errorMessage = LanguageManager.getLocalizedString(appContext, R.string.validation_empty_note)
            )
            return
        }

        pendingTasksSnapshot = currentTasks

        viewModelScope.launch {
            try {
                val bitmap = wallpaperApplier.generatePreview(
                    title = state.title.trim(),
                    tasks = currentTasks.map { it.text },
                    fontFamily = state.fontFamily,
                    textSizeSp = state.textSize,
                    stickyNotePosition = state.stickyNotePosition,
                    pageBackgroundColor = state.pageBackgroundColor,
                    noteColor = state.noteColor,
                    textColor = state.textColor,
                    noteStyle = state.noteStyle
                )
                _previewBitmap.value = bitmap
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = LanguageManager.getLocalizedString(
                        appContext,
                        R.string.status_wallpaper_preview_error,
                        e.localizedMessage ?: e.javaClass.simpleName
                    )
                )
            }
        }
    }

    fun confirmSave() {
        val bitmap = _previewBitmap.value ?: return

        viewModelScope.launch {
            val state = _uiState.value
            val createdAt = originalCreatedAt ?: System.currentTimeMillis()
            val note = NoteEntity(
                id = persistedNoteId,
                title = state.title.trim(),
                type = NoteType.WALLPAPER,
                createdAt = createdAt,
                fontFamily = state.fontFamily,
                textSize = state.textSize,
                backgroundId = state.backgroundId,
                stickyNotePosition = state.stickyNotePosition,
                wallpaperPosition = state.position,
                isCalendarConnected = state.isCalendarConnected,
                pageBackgroundColor = state.pageBackgroundColor,
                noteColor = state.noteColor,
                textColor = state.textColor,
                noteStyle = state.noteStyle
            )

            val taskEntities = pendingTasksSnapshot.mapIndexed { index, item ->
                item.copy(id = 0, noteId = 0, orderIndex = index)
            }

            try {
                val savedId = repository.saveNoteWithTasks(note, taskEntities)
                persistedNoteId = savedId
                originalCreatedAt = createdAt
                CalendarObserverScheduler.syncRegistration(appContext)

                wallpaperApplier.apply(bitmap, state.position)
                activeWallpaperPreferences.setActiveWallpaperNoteId(savedId)
                _uiState.value = _uiState.value.copy(isEditing = true, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = LanguageManager.getLocalizedString(
                        appContext,
                        R.string.status_wallpaper_apply_error,
                        e.localizedMessage ?: e.javaClass.simpleName
                    )
                )
            } finally {
                _previewBitmap.value = null
            }
        }
    }

    fun cancelPreview() {
        _previewBitmap.value = null
    }

    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    override fun onCleared() {
        _previewBitmap.value = null
    }
}
