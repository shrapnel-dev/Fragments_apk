package com.shazaya.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.shazaya.app.data.local.db.entity.DownloadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity): Long

    @Update
    suspend fun update(download: DownloadEntity)

    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status IN ('pending', 'running', 'paused') ORDER BY createdAt ASC")
    fun observeActive(): Flow<List<DownloadEntity>>

    @Query("SELECT COUNT(*) FROM downloads WHERE status IN ('pending', 'running', 'paused')")
    fun observeActiveCount(): Flow<Int>

    @Query("SELECT * FROM downloads WHERE id = :id")
    suspend fun getById(id: Long): DownloadEntity?

    @Query("UPDATE downloads SET status = :status, downloadedBytes = :downloadedBytes, progressPercent = :progress, speedBps = :speed, totalBytes = :total, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProgress(
        id: Long,
        status: String,
        downloadedBytes: Long,
        total: Long,
        progress: Int,
        speed: Long,
        updatedAt: Long
    )

    @Query("UPDATE downloads SET status = :status, filePath = :filePath, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatusWithFile(id: Long, status: String, filePath: String, updatedAt: Long)

    @Query("UPDATE downloads SET status = :status, errorMessage = :error, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatusWithError(id: Long, status: String, error: String, updatedAt: Long)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM downloads WHERE status = 'completed'")
    suspend fun clearCompleted()

    @Query("DELETE FROM downloads")
    suspend fun clearAll()
}
