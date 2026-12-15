package org.zahidzta.project.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.NoteType
import org.zahidzta.project.data.local.entity.TaskItemEntity

@Dao
interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteById(noteId: Long)

    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun getById(noteId: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE calendar_connected = 1")
    suspend fun getCalendarConnectedNotes(): List<NoteEntity>

    // Para el Dashboard: separado por pestaña (Wallpaper / Widgets)
    @Query("SELECT * FROM notes WHERE type = :type ORDER BY created_at DESC")
    fun getByType(type: NoteType): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY created_at DESC")
    fun getAll(): Flow<List<NoteEntity>>

    @Query("DELETE FROM task_items WHERE note_id = :noteId")
    suspend fun deleteTasksForNote(noteId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTasks(tasks: List<TaskItemEntity>)

    @Transaction
    suspend fun upsertNote(note: NoteEntity): Long {
        return if (note.id == 0L) {
            insert(note)
        } else {
            update(note)
            note.id
        }
    }

    @Transaction
    suspend fun saveNoteWithTasks(note: NoteEntity, tasks: List<TaskItemEntity>): Long {
        val noteId = upsertNote(note)
        deleteTasksForNote(noteId)
        val sanitized = tasks
            .filter { it.text.isNotBlank() }
            .mapIndexed { index, task ->
                task.copy(id = 0, noteId = noteId, orderIndex = index)
            }
        if (sanitized.isNotEmpty()) {
            insertTasks(sanitized)
        }
        return noteId
    }
}