package com.videoconverter.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.videoconverter.data.local.entity.QueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QueueDao {

    @Query("SELECT * FROM conversion_queue ORDER BY createdAt ASC")
    fun getAllQueueTasks(): Flow<List<QueueEntity>>

    @Query("SELECT * FROM conversion_queue WHERE status = :status ORDER BY createdAt ASC")
    fun getTasksByStatus(status: String): Flow<List<QueueEntity>>

    @Query("SELECT * FROM conversion_queue WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): QueueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: QueueEntity)

    @Update
    suspend fun updateTask(task: QueueEntity)

    @Delete
    suspend fun deleteTask(task: QueueEntity)

    @Query("DELETE FROM conversion_queue WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM conversion_queue WHERE status = 'COMPLETED'")
    suspend fun clearCompleted()

    @Query("DELETE FROM conversion_queue")
    suspend fun clearAll()
}
