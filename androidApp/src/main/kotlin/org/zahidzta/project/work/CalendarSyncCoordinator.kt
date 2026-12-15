package org.zahidzta.project.work

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.zahidzta.project.ZtickyApp
import org.zahidzta.project.calendar.CalendarReader
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.TaskItemEntity
import org.zahidzta.project.data.local.entity.WallpaperPosition
import org.zahidzta.project.data.local.entity.WidgetContentType
import org.zahidzta.project.widget.WidgetContentSync

object CalendarSyncCoordinator {

    private val syncMutex = Mutex()

    fun hasTasksChanged(existingTitles: List<String>, newTitles: List<String>): Boolean =
        existingTitles != newTitles

    fun mergeTasks(
        noteId: Long,
        existingTasks: List<TaskItemEntity>,
        calendarTitles: List<String>
    ): List<TaskItemEntity> {
        val manualTasks = existingTasks.filter { !it.isFromCalendar && it.text.isNotBlank() }
        val manualKeys = manualTasks.mapTo(HashSet()) { it.text.trim().lowercase() }
        val previousCalendarCompletion = existingTasks
            .filter { it.isFromCalendar }
            .associate { it.text.trim().lowercase() to it.isCompleted }

        val merged = mutableListOf<TaskItemEntity>()
        manualTasks.forEachIndexed { index, item ->
            merged.add(
                item.copy(
                    id = 0,
                    noteId = noteId,
                    text = item.text.trim(),
                    orderIndex = index,
                    isFromCalendar = false
                )
            )
        }

        val distinctCalendar = CalendarReader.distinctTitles(calendarTitles)
        for (title in distinctCalendar) {
            val key = title.trim().lowercase()
            if (key in manualKeys) continue
            merged.add(
                TaskItemEntity(
                    id = 0,
                    noteId = noteId,
                    text = title.trim(),
                    orderIndex = merged.size,
                    isCompleted = previousCalendarCompletion[key] ?: false,
                    isFromCalendar = true
                )
            )
        }
        return merged
    }

    fun hasTaskListChanged(existing: List<TaskItemEntity>, merged: List<TaskItemEntity>): Boolean {
        val current = existing.map { Triple(it.text.trim(), it.isCompleted, it.isFromCalendar) }
        val next = merged.map { Triple(it.text.trim(), it.isCompleted, it.isFromCalendar) }
        return current != next
    }

    /**
     * Synchronizes all calendar-connected notes against today's local calendar events,
     * preserving manual tasks and checklist completion states.
     * Returns true if at least one calendar-connected note exists and calendar permission is granted.
     */
    suspend fun syncConnectedNotes(context: Context): Boolean = syncMutex.withLock {
        val appContext = context.applicationContext
        val appContainer = (appContext as ZtickyApp).appContainer
        val repository = appContainer.notesRepository
        val calendarReader = appContainer.calendarReader
        val wallpaperApplier = appContainer.wallpaperApplier

        if (!calendarReader.hasCalendarPermission()) {
            return@withLock false
        }

        val connectedNotes = repository.getCalendarConnectedNotes()
        if (connectedNotes.isEmpty()) {
            return@withLock false
        }

        val todayTitles = withContext(Dispatchers.IO) {
            calendarReader.getTodayEvents().map { it.title }
        }
        val activeWallpaperNoteId = appContainer.activeWallpaperPreferences.getActiveWallpaperNoteId()
        val wallpaperNotes = connectedNotes.filter { it.type == NoteType.WALLPAPER }
        val targetWallpaperId = wallpaperNotes.firstOrNull { it.id == activeWallpaperNoteId }?.id
            ?: wallpaperNotes.maxByOrNull { it.createdAt }?.id

        for (note in connectedNotes) {
            val existingTasks = repository.getTasksForNoteOnce(note.id)
            val mergedTasks = mergeTasks(note.id, existingTasks, todayTitles)
            if (!hasTaskListChanged(existingTasks, mergedTasks)) {
                continue
            }

            repository.replaceTaskEntities(note.id, mergedTasks)

            when (note.type) {
                NoteType.WALLPAPER -> {
                    if (note.id == targetWallpaperId) {
                        val bitmap = wallpaperApplier.generatePreview(
                            title = note.title,
                            tasks = mergedTasks.map { it.text },
                            fontFamily = note.fontFamily,
                            textSizeSp = note.textSize,
                            stickyNotePosition = note.stickyNotePosition,
                            pageBackgroundColor = note.pageBackgroundColor,
                            noteColor = note.noteColor,
                            textColor = note.textColor,
                            noteStyle = note.noteStyle
                        )
                        try {
                            wallpaperApplier.apply(
                                bitmap,
                                note.wallpaperPosition ?: WallpaperPosition.HOME_SCREEN
                            )
                        } finally {
                            bitmap.recycle()
                        }
                    }
                }
                NoteType.WIDGET -> {
                    val freshTasks = repository.getTasksForNoteOnce(note.id)
                    WidgetContentSync.syncNote(
                        context = appContext,
                        noteId = note.id,
                        title = note.title,
                        tasks = freshTasks,
                        contentType = note.widgetContentType ?: WidgetContentType.LISTA,
                        backgroundId = note.backgroundId,
                        fontFamily = note.fontFamily,
                        textSize = note.textSize,
                        pageBackgroundColor = note.pageBackgroundColor,
                        noteColor = note.noteColor,
                        textColor = note.textColor,
                        noteStyle = note.noteStyle
                    )
                }
            }
        }

        true
    }
}
