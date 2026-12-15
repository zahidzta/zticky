package org.zahidzta.project.data.repository

import kotlinx.coroutines.flow.Flow
import org.zahidzta.project.data.local.dao.NoteDao
import org.zahidzta.project.data.local.dao.TaskItemDao
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.TaskItemEntity

class NotesRepository(
    private val noteDao: NoteDao,
    private val taskItemDao: TaskItemDao
) {
    // --- Notes ---
    fun getNotesByType(type: NoteType): Flow<List<NoteEntity>> =
        noteDao.getByType(type)

    suspend fun getNoteById(noteId: Long): NoteEntity? =
        noteDao.getById(noteId)

    suspend fun saveNote(note: NoteEntity): Long =
        noteDao.upsertNote(note)

    suspend fun updateNote(note: NoteEntity) =
        noteDao.update(note)

    suspend fun deleteNote(note: NoteEntity) =
        noteDao.delete(note) // gracias al CASCADE, borra sus tasks también

    // --- Tasks ---
    fun getTasksForNote(noteId: Long): Flow<List<TaskItemEntity>> =
        taskItemDao.getTasksForNote(noteId)

    suspend fun getTasksForNoteOnce(noteId: Long): List<TaskItemEntity> =
        taskItemDao.getTasksForNoteOnce(noteId)

    suspend fun saveTasks(tasks: List<TaskItemEntity>) =
        taskItemDao.insertAll(tasks)

    suspend fun setTaskCompleted(taskId: Long, completed: Boolean) =
        taskItemDao.setCompleted(taskId, completed)

    // Guarda una nota completa junto con sus tareas en una sola operación atómica
    suspend fun saveNoteWithTasks(note: NoteEntity, tasks: List<TaskItemEntity>): Long =
        noteDao.saveNoteWithTasks(note, tasks)

    suspend fun getCalendarConnectedNotes(): List<NoteEntity> =
        noteDao.getCalendarConnectedNotes()

    suspend fun replaceTasks(noteId: Long, taskTexts: List<String>) {
        val entities = taskTexts
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .mapIndexed { index, text -> TaskItemEntity(noteId = noteId, text = text, orderIndex = index) }
        taskItemDao.replaceTasksForNote(noteId, entities)
    }

    suspend fun replaceTaskEntities(noteId: Long, tasks: List<TaskItemEntity>) {
        val sanitized = tasks
            .filter { it.text.isNotBlank() }
            .mapIndexed { index, task ->
                task.copy(id = 0, noteId = noteId, text = task.text.trim(), orderIndex = index)
            }
        taskItemDao.replaceTasksForNote(noteId, sanitized)
    }

    suspend fun toggleTaskCompleted(taskId: Long): Boolean? =
        taskItemDao.toggleAndGetCompleted(taskId)

    suspend fun isTaskCompletedNow(taskId: Long): Boolean? =
        taskItemDao.isCompleted(taskId)
}