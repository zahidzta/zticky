package org.zahidzta.project.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.zahidzta.project.data.local.entity.TaskItemEntity

@Dao
interface TaskItemDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(task: TaskItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(tasks: List<TaskItemEntity>)

    @Update
    suspend fun update(task: TaskItemEntity)

    @Delete
    suspend fun delete(task: TaskItemEntity)

    @Query("DELETE FROM task_items WHERE note_id = :noteId")
    suspend fun deleteAllForNote(noteId: Long)

    // Ordenadas por order_index para respetar el drag & drop del usuario
    @Query("SELECT * FROM task_items WHERE note_id = :noteId ORDER BY order_index ASC")
    fun getTasksForNote(noteId: Long): Flow<List<TaskItemEntity>>

    @Query("SELECT * FROM task_items WHERE note_id = :noteId ORDER BY order_index ASC")
    suspend fun getTasksForNoteOnce(noteId: Long): List<TaskItemEntity>

    // Útil para el Checklist del widget: marcar/desmarcar sin tocar el resto
    @Query("UPDATE task_items SET is_completed = :completed WHERE id = :taskId")
    suspend fun setCompleted(taskId: Long, completed: Boolean)

    @Query("SELECT is_completed FROM task_items WHERE id = :taskId")
    suspend fun isCompleted(taskId: Long): Boolean?

    @Query("UPDATE task_items SET is_completed = CASE WHEN is_completed = 0 THEN 1 ELSE 0 END WHERE id = :taskId")
    suspend fun toggleCompletedAtomic(taskId: Long): Int

    @Transaction
    suspend fun toggleAndGetCompleted(taskId: Long): Boolean? {
        val updated = toggleCompletedAtomic(taskId)
        if (updated == 0) return null
        return isCompleted(taskId)
    }

    @Transaction
    suspend fun replaceTasksForNote(noteId: Long, tasks: List<TaskItemEntity>) {
        deleteAllForNote(noteId)
        if (tasks.isNotEmpty()) {
            insertAll(tasks)
        }
    }
}