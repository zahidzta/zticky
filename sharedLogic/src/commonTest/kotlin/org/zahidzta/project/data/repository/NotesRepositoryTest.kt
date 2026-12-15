package org.zahidzta.project.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.zahidzta.project.data.local.dao.NoteDao
import org.zahidzta.project.data.local.dao.TaskItemDao
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.TaskItemEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NotesRepositoryTest {

    private class FakeDatabase {
        val notes = MutableStateFlow<List<NoteEntity>>(emptyList())
        val tasks = MutableStateFlow<List<TaskItemEntity>>(emptyList())
        var nextNoteId = 1L
        var nextTaskId = 1L

        val noteDao = object : NoteDao {
            override suspend fun insert(note: NoteEntity): Long {
                val id = if (note.id == 0L) nextNoteId++ else note.id
                notes.value = notes.value + note.copy(id = id)
                return id
            }

            override suspend fun update(note: NoteEntity) {
                notes.value = notes.value.map { if (it.id == note.id) note else it }
            }

            override suspend fun delete(note: NoteEntity) {
                notes.value = notes.value.filterNot { it.id == note.id }
                tasks.value = tasks.value.filterNot { it.noteId == note.id }
            }

            override suspend fun deleteById(noteId: Long) {
                notes.value = notes.value.filterNot { it.id == noteId }
                tasks.value = tasks.value.filterNot { it.noteId == noteId }
            }

            override suspend fun getById(noteId: Long): NoteEntity? =
                notes.value.firstOrNull { it.id == noteId }

            override suspend fun getCalendarConnectedNotes(): List<NoteEntity> =
                notes.value.filter { it.isCalendarConnected }

            override fun getByType(type: NoteType): Flow<List<NoteEntity>> =
                notes.map { list -> list.filter { it.type == type }.sortedByDescending { it.createdAt } }

            override fun getAll(): Flow<List<NoteEntity>> =
                notes.map { list -> list.sortedByDescending { it.createdAt } }

            override suspend fun deleteTasksForNote(noteId: Long) {
                tasks.value = tasks.value.filterNot { it.noteId == noteId }
            }

            override suspend fun insertTasks(tasks: List<TaskItemEntity>) {
                val assigned = tasks.map { task ->
                    val id = if (task.id == 0L) nextTaskId++ else task.id
                    task.copy(id = id)
                }
                this@FakeDatabase.tasks.value = this@FakeDatabase.tasks.value + assigned
            }
        }

        val taskItemDao = object : TaskItemDao {
            override suspend fun insert(task: TaskItemEntity): Long {
                val id = if (task.id == 0L) nextTaskId++ else task.id
                tasks.value = tasks.value + task.copy(id = id)
                return id
            }

            override suspend fun insertAll(tasks: List<TaskItemEntity>) {
                noteDao.insertTasks(tasks)
            }

            override suspend fun update(task: TaskItemEntity) {
                tasks.value = tasks.value.map { if (it.id == task.id) task else it }
            }

            override suspend fun delete(task: TaskItemEntity) {
                tasks.value = tasks.value.filterNot { it.id == task.id }
            }

            override suspend fun deleteAllForNote(noteId: Long) {
                noteDao.deleteTasksForNote(noteId)
            }

            override fun getTasksForNote(noteId: Long): Flow<List<TaskItemEntity>> =
                tasks.map { list -> list.filter { it.noteId == noteId }.sortedBy { it.orderIndex } }

            override suspend fun getTasksForNoteOnce(noteId: Long): List<TaskItemEntity> =
                tasks.value.filter { it.noteId == noteId }.sortedBy { it.orderIndex }

            override suspend fun setCompleted(taskId: Long, completed: Boolean) {
                tasks.value = tasks.value.map {
                    if (it.id == taskId) it.copy(isCompleted = completed) else it
                }
            }

            override suspend fun isCompleted(taskId: Long): Boolean? =
                tasks.value.firstOrNull { it.id == taskId }?.isCompleted

            override suspend fun toggleCompletedAtomic(taskId: Long): Int {
                var updated = 0
                tasks.value = tasks.value.map {
                    if (it.id == taskId) {
                        updated = 1
                        it.copy(isCompleted = !it.isCompleted)
                    } else {
                        it
                    }
                }
                return updated
            }
        }
    }

    @Test
    fun saveNoteWithTasksInsertsSanitizesAndUpdatesWithoutCascadeLoss() = runTest {
        val db = FakeDatabase()
        val repository = NotesRepository(db.noteDao, db.taskItemDao)

        val initialNote = NoteEntity(
            title = "Groceries",
            type = NoteType.WIDGET,
            createdAt = 1000L,
            backgroundId = "style_1"
        )
        val initialTasks = listOf(
            TaskItemEntity(id = 999L, noteId = 777L, text = "Milk", orderIndex = 5, isCompleted = true),
            TaskItemEntity(id = 998L, noteId = 777L, text = "   ", orderIndex = 6),
            TaskItemEntity(id = 997L, noteId = 777L, text = "Bread", orderIndex = 7)
        )

        val noteId = repository.saveNoteWithTasks(initialNote, initialTasks)
        assertEquals(1L, noteId)

        val savedTasks = repository.getTasksForNoteOnce(noteId)
        assertEquals(2, savedTasks.size)
        assertEquals(listOf("Milk", "Bread"), savedTasks.map { it.text })
        assertEquals(listOf(0, 1), savedTasks.map { it.orderIndex })
        assertTrue(savedTasks[0].isCompleted)
        assertTrue(savedTasks.all { it.noteId == noteId && it.id != 999L && it.id != 997L })

        // Updating existing note preserves noteId and updates tasks cleanly
        val updatedId = repository.saveNoteWithTasks(
            initialNote.copy(id = noteId, title = "Updated Groceries"),
            listOf(TaskItemEntity(noteId = 0, text = "Eggs", orderIndex = 0))
        )
        assertEquals(noteId, updatedId)
        assertEquals("Updated Groceries", repository.getNoteById(noteId)?.title)
        assertEquals(listOf("Eggs"), repository.getTasksForNote(noteId).first().map { it.text })
    }

    @Test
    fun replaceTasksTrimsFiltersAndOrders() = runTest {
        val db = FakeDatabase()
        val repository = NotesRepository(db.noteDao, db.taskItemDao)
        val noteId = repository.saveNote(
            NoteEntity(title = "Today", type = NoteType.WALLPAPER, createdAt = 1000L, backgroundId = "bg_1")
        )

        repository.replaceTasks(noteId, listOf("  Standup  ", "", "   ", "Review PR"))

        val tasks = repository.getTasksForNoteOnce(noteId)
        assertEquals(listOf("Standup", "Review PR"), tasks.map { it.text })
        assertEquals(listOf(0, 1), tasks.map { it.orderIndex })
    }

    @Test
    fun toggleTaskCompletedFlipsStateAndReturnsNullForMissing() = runTest {
        val db = FakeDatabase()
        val repository = NotesRepository(db.noteDao, db.taskItemDao)
        val noteId = repository.saveNoteWithTasks(
            NoteEntity(title = "Checklist", type = NoteType.WIDGET, createdAt = 1000L, backgroundId = "style_1"),
            listOf(TaskItemEntity(noteId = 0, text = "Task A", orderIndex = 0))
        )
        val taskId = repository.getTasksForNoteOnce(noteId).single().id

        assertEquals(false, repository.isTaskCompletedNow(taskId))
        assertEquals(true, repository.toggleTaskCompleted(taskId))
        assertEquals(true, repository.isTaskCompletedNow(taskId))
        assertEquals(false, repository.toggleTaskCompleted(taskId))
        assertFalse(repository.isTaskCompletedNow(taskId)!!)

        assertNull(repository.toggleTaskCompleted(999999L))
        assertNull(repository.isTaskCompletedNow(999999L))
    }
}
