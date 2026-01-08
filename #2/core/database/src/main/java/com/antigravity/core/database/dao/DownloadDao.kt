package com.antigravity.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.antigravity.core.database.entity.DownloadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {

    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun getAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status IN ('DOWNLOADING', 'QUEUED') ORDER BY createdAt ASC")
    fun getActiveDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status = 'COMPLETED' ORDER BY completedAt DESC")
    fun getCompletedDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status = 'FAILED' ORDER BY createdAt DESC")
    fun getFailedDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status = 'PAUSED' ORDER BY createdAt DESC")
    fun getPausedDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE id = :taskId")
    suspend fun getDownloadById(taskId: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE id = :taskId")
    fun observeDownload(taskId: String): Flow<DownloadEntity?>

    @Query("SELECT * FROM downloads WHERE videoId = :videoId")
    suspend fun getDownloadByVideoId(videoId: String): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadEntity)

    @Update
    suspend fun updateDownload(download: DownloadEntity)

    @Query("UPDATE downloads SET status = :status WHERE id = :taskId")
    suspend fun updateStatus(taskId: String, status: String)

    @Query("UPDATE downloads SET progress = :progress, downloadedBytes = :bytes, speed = :speed WHERE id = :taskId")
    suspend fun updateProgress(taskId: String, progress: Float, bytes: Long, speed: Long)

    @Query("UPDATE downloads SET status = 'COMPLETED', completedAt = :timestamp, outputPath = :path WHERE id = :taskId")
    suspend fun markCompleted(taskId: String, timestamp: Long, path: String)

    @Query("UPDATE downloads SET status = 'FAILED', errorMessage = :error, retryCount = retryCount + 1 WHERE id = :taskId")
    suspend fun markFailed(taskId: String, error: String)

    @Query("DELETE FROM downloads WHERE id = :taskId")
    suspend fun deleteDownload(taskId: String)

    @Query("DELETE FROM downloads WHERE status = 'COMPLETED'")
    suspend fun clearCompletedDownloads()

    @Query("DELETE FROM downloads WHERE status = 'FAILED'")
    suspend fun clearFailedDownloads()
}
