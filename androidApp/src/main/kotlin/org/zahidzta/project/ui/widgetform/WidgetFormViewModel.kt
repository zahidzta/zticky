package org.zahidzta.project.ui.widgetform

import android.content.Context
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
import org.zahidzta.project.data.local.entity.TaskItemEntity
import org.zahidzta.project.data.local.entity.WidgetContentType
import org.zahidzta.project.data.repository.NotesRepository
import org.zahidzta.project.ui.settings.LanguageManager
import org.zahidzta.project.widget.WidgetContentSync
import org.zahidzta.project.widget.WidgetPinner
import org.zahidzta.project.work.CalendarObserverScheduler

data class WidgetFormState(
    val title: String = "",
    val fontFamily: String = "Default",
    val textSize: Float = 16f,
    val backgroundId: String = "style_1",
    val pageBackgroundColor: Long = 0x00000000L,
    val noteColor: Long = 0xFF1C1C22L,
    val textColor: Long = 0xFFF2F2F5L,
    val noteStyle: NoteStyle = NoteStyle.CLASSIC,
    val contentType: WidgetContentType = WidgetContentType.LISTA,
    val isCalendarConnected: Boolean = false,
    val isLoading: Boolean = true,
    val isSaved: Boolean = false,
    val exitAfterError: Boolean = false,
    val isEditing: Boolean = false,
    val errorMessage: String? = null
)

class WidgetFormViewModel(
    private val repository: NotesRepository,
    private val calendarReader: CalendarReader,
    private val widgetPinner: WidgetPinner,
    private val context: Context,
    private val noteId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(WidgetFormState())
    val uiState: StateFlow<WidgetFormState> = _uiState.asStateFlow()

    val tasks = mutableStateListOf<TaskUiItem>()

    private var persistedNoteId: Long = noteId?.takeIf { it != -1L } ?: 0L
    private var originalCreatedAt: Long? = null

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
                    contentType = note.widgetContentType ?: WidgetContentType.LISTA,
                    isCalendarConnected = note.isCalendarConnected,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = LanguageManager.getLocalizedString(context, R.string.error_note_not_found)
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

    fun updateContentType(value: WidgetContentType) {
        _uiState.value = _uiState.value.copy(contentType = value)
    }

    fun connectCalendar() {
        viewModelScope.launch {
            try {
                val todayTitles = withContext(Dispatchers.IO) {
                    calendarReader.getTodayEvents().map { it.title }
                }
                val manualTasks = tasks.filter { !it.isFromCalendar && it.text.isNotBlank() }
                val manualKeys = manualTasks.mapTo(HashSet()) { it.text.trim().lowercase() }
                val previousCalCompletion = tasks
                    .filter { it.isFromCalendar }
                    .associate { it.text.trim().lowercase() to it.completed }
                val calendarItems = CalendarReader.distinctTitles(todayTitles)
                    .filter { it.trim().lowercase() !in manualKeys }
                    .map { title ->
                        TaskUiItem(
                            text = title,
                            completed = previousCalCompletion[title.trim().lowercase()] ?: false,
                            isFromCalendar = true
                        )
                    }

                tasks.clear()
                tasks.addAll(manualTasks)
                tasks.addAll(calendarItems)

                if (todayTitles.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isCalendarConnected = true,
                        errorMessage = LanguageManager.getLocalizedString(context, R.string.calendar_no_events_today)
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isCalendarConnected = true)
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = LanguageManager.getLocalizedString(context, R.string.calendar_read_error)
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

    fun toggleTaskCompleted(index: Int) {
        if (index in tasks.indices) tasks[index].completed = !tasks[index].completed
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

    fun save() {
        val currentTasks = tasks.filter { it.text.isNotBlank() }
        val state = _uiState.value
        if (state.title.isBlank() && currentTasks.isEmpty()) {
            _uiState.value = state.copy(
                errorMessage = LanguageManager.getLocalizedString(context, R.string.validation_empty_note)
            )
            return
        }

        val wasEditing = state.isEditing

        viewModelScope.launch {
            val createdAt = originalCreatedAt ?: System.currentTimeMillis()
            val trimmedTitle = state.title.trim()
            val note = NoteEntity(
                id = persistedNoteId,
                title = trimmedTitle,
                type = NoteType.WIDGET,
                createdAt = createdAt,
                fontFamily = state.fontFamily,
                textSize = state.textSize,
                backgroundId = state.backgroundId,
                widgetContentType = state.contentType,
                isCalendarConnected = state.isCalendarConnected,
                pageBackgroundColor = state.pageBackgroundColor,
                noteColor = state.noteColor,
                textColor = state.textColor,
                noteStyle = state.noteStyle
            )

            val taskEntities = currentTasks.mapIndexed { index, item ->
                TaskItemEntity(
                    noteId = 0,
                    text = item.text.trim(),
                    orderIndex = index,
                    isCompleted = item.completed,
                    isFromCalendar = item.isFromCalendar
                )
            }

            val savedNoteId = repository.saveNoteWithTasks(note, taskEntities)
            persistedNoteId = savedNoteId
            originalCreatedAt = createdAt
            CalendarObserverScheduler.syncRegistration(context)

            if (wasEditing) {
                val freshTasks = repository.getTasksForNoteOnce(savedNoteId)
                WidgetContentSync.syncNote(
                    context = context,
                    noteId = savedNoteId,
                    title = trimmedTitle,
                    tasks = freshTasks,
                    contentType = state.contentType,
                    backgroundId = state.backgroundId,
                    fontFamily = state.fontFamily,
                    textSize = state.textSize,
                    pageBackgroundColor = state.pageBackgroundColor,
                    noteColor = state.noteColor,
                    textColor = state.textColor,
                    noteStyle = state.noteStyle
                )
                _uiState.value = _uiState.value.copy(isEditing = true, isSaved = true)
            } else {
                val pinRequested = widgetPinner.requestPin(savedNoteId)
                if (pinRequested) {
                    _uiState.value = _uiState.value.copy(isEditing = true, isSaved = true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isEditing = true,
                        exitAfterError = true,
                        errorMessage = LanguageManager.getLocalizedString(context, R.string.status_widget_pin_unsupported)
                    )
                }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null, exitAfterError = false)
    }
}
