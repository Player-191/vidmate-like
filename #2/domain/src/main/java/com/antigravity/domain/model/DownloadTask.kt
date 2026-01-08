package com.antigravity.domain.model

import java.util.UUID

/**
 * Represents a download task with progress tracking.
 */
data class DownloadTask(
    val id: String = UUID.randomUUID().toString(),
    val video: Video,
    val format: VideoFormat,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progress: Float = 0f, // 0.0 to 1.0
    val downloadedBytes: Long = 0,
    val totalBytes: Long = format.fileSize,
    val speed: Long = 0, // bytes per second
    val createdAt: Long = System.currentTimeMillis(),
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val outputPath: String? = null,
    val errorMessage: String? = null,
    val retryCount: Int = 0
) {
    /**
     * Estimated time remaining in seconds.
     */
    val estimatedTimeRemaining: Long
        get() = if (speed > 0) {
            (totalBytes - downloadedBytes) / speed
        } else {
            0
        }

    /**
     * Check if download can be resumed.
     */
    val isResumable: Boolean
        get() = status == DownloadStatus.PAUSED || status == DownloadStatus.FAILED

    /**
     * Check if download is active.
     */
    val isActive: Boolean
        get() = status == DownloadStatus.DOWNLOADING || status == DownloadStatus.QUEUED

    /**
     * Check if download completed successfully.
     */
    val isCompleted: Boolean
        get() = status == DownloadStatus.COMPLETED
}

/**
 * Download status states.
 */
enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
    CONVERTING // For audio extraction
}

/**
 * Download queue state.
 */
data class DownloadQueue(
    val activeDownloads: List<DownloadTask> = emptyList(),
    val queuedDownloads: List<DownloadTask> = emptyList(),
    val completedDownloads: List<DownloadTask> = emptyList(),
    val failedDownloads: List<DownloadTask> = emptyList()
) {
    val totalActive: Int get() = activeDownloads.size
    val totalQueued: Int get() = queuedDownloads.size
    val totalCompleted: Int get() = completedDownloads.size
    val totalFailed: Int get() = failedDownloads.size
    
    val isEmpty: Boolean get() = 
        activeDownloads.isEmpty() && 
        queuedDownloads.isEmpty() && 
        completedDownloads.isEmpty() &&
        failedDownloads.isEmpty()
}
