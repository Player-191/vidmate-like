package com.antigravity.domain.repository

import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.DownloadQueue
import com.antigravity.domain.model.DownloadTask
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoFormat
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for download operations.
 */
interface DownloadRepository {

    /**
     * Start a new download.
     */
    suspend fun startDownload(video: Video, format: VideoFormat): Result<DownloadTask>

    /**
     * Pause an active download.
     */
    suspend fun pauseDownload(taskId: String): Result<Unit>

    /**
     * Resume a paused download.
     */
    suspend fun resumeDownload(taskId: String): Result<Unit>

    /**
     * Cancel a download (active or queued).
     */
    suspend fun cancelDownload(taskId: String): Result<Unit>

    /**
     * Retry a failed download.
     */
    suspend fun retryDownload(taskId: String): Result<DownloadTask>

    /**
     * Delete a completed download.
     */
    suspend fun deleteDownload(taskId: String): Result<Unit>

    /**
     * Get download task by ID.
     */
    suspend fun getDownloadById(taskId: String): Result<DownloadTask>

    /**
     * Observe download progress for a specific task.
     */
    fun observeDownloadProgress(taskId: String): Flow<DownloadTask>

    /**
     * Observe all downloads (the queue).
     */
    fun observeDownloadQueue(): Flow<DownloadQueue>

    /**
     * Get all active downloads.
     */
    fun getActiveDownloads(): Flow<List<DownloadTask>>

    /**
     * Get completed downloads history.
     */
    fun getDownloadHistory(): Flow<List<DownloadTask>>

    /**
     * Check if video is already downloaded.
     */
    suspend fun isVideoDownloaded(videoId: String): Boolean

    /**
     * Get download task for a video if exists.
     */
    suspend fun getDownloadForVideo(videoId: String): DownloadTask?

    /**
     * Clear all completed downloads from history.
     */
    suspend fun clearDownloadHistory(): Result<Unit>

    /**
     * Clear all failed downloads.
     */
    suspend fun clearFailedDownloads(): Result<Unit>
}
