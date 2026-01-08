package com.antigravity.data.repository

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.antigravity.core.common.result.AppException
import com.antigravity.core.common.result.Result
import com.antigravity.core.database.dao.DownloadDao
import com.antigravity.core.database.dao.VideoDao
import com.antigravity.core.database.entity.DownloadEntity
import com.antigravity.data.mapper.toDownloadTask
import com.antigravity.data.mapper.toEntity
import com.antigravity.data.mapper.toVideo
import com.antigravity.domain.model.DownloadQueue
import com.antigravity.domain.model.DownloadStatus
import com.antigravity.domain.model.DownloadTask
import com.antigravity.domain.model.FileExtension
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoFormat
import com.antigravity.domain.model.VideoQuality
import com.antigravity.domain.repository.DownloadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val downloadDao: DownloadDao,
    private val videoDao: VideoDao
) : DownloadRepository {

    override suspend fun startDownload(video: Video, format: VideoFormat): Result<DownloadTask> {
        return try {
            // Create download task
            val task = DownloadTask(
                id = UUID.randomUUID().toString(),
                video = video,
                format = format,
                status = DownloadStatus.QUEUED,
                createdAt = System.currentTimeMillis()
            )
            
            // Save to database
            downloadDao.insertDownload(task.toEntity())
            
            // TODO: Start WorkManager worker for actual download
            // For now, just return the queued task
            
            Result.Success(task)
        } catch (e: Exception) {
            Result.Error(AppException.Download.StartFailed(e.message ?: "Failed to start download"))
        }
    }

    override suspend fun pauseDownload(taskId: String): Result<Unit> {
        return try {
            downloadDao.updateStatus(taskId, DownloadStatus.PAUSED.name)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Download.PauseFailed(e.message ?: "Failed to pause"))
        }
    }

    override suspend fun resumeDownload(taskId: String): Result<Unit> {
        return try {
            downloadDao.updateStatus(taskId, DownloadStatus.QUEUED.name)
            // TODO: Trigger WorkManager to resume
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Download.ResumeFailed(e.message ?: "Failed to resume"))
        }
    }

    override suspend fun cancelDownload(taskId: String): Result<Unit> {
        return try {
            downloadDao.updateStatus(taskId, DownloadStatus.CANCELLED.name)
            downloadDao.deleteDownload(taskId)
            // TODO: Cancel WorkManager worker
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Download.CancelFailed(e.message ?: "Failed to cancel"))
        }
    }

    override suspend fun retryDownload(taskId: String): Result<DownloadTask> {
        return try {
            val entity = downloadDao.getDownloadById(taskId)
                ?: return Result.Error(AppException.Download.NotFound("Download not found"))
            
            downloadDao.updateStatus(taskId, DownloadStatus.QUEUED.name)
            
            val video = videoDao.getVideoById(entity.videoId)?.toVideo()
                ?: return Result.Error(AppException.Video.NotFound("Video not found"))
            
            val format = createFormatFromEntity(entity)
            val task = entity.toDownloadTask(video, format)
            
            Result.Success(task.copy(status = DownloadStatus.QUEUED))
        } catch (e: Exception) {
            Result.Error(AppException.Download.RetryFailed(e.message ?: "Failed to retry"))
        }
    }

    override suspend fun deleteDownload(taskId: String): Result<Unit> {
        return try {
            val entity = downloadDao.getDownloadById(taskId)
            entity?.outputPath?.let { path ->
                // Delete the file if exists
                // In production, use proper file deletion
            }
            downloadDao.deleteDownload(taskId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Storage.DeleteFailed(e.message ?: "Failed to delete"))
        }
    }

    override suspend fun getDownloadById(taskId: String): Result<DownloadTask> {
        return try {
            val entity = downloadDao.getDownloadById(taskId)
                ?: return Result.Error(AppException.Download.NotFound("Download not found"))
            
            val video = videoDao.getVideoById(entity.videoId)?.toVideo()
                ?: return Result.Error(AppException.Video.NotFound("Video not found"))
            
            val format = createFormatFromEntity(entity)
            Result.Success(entity.toDownloadTask(video, format))
        } catch (e: Exception) {
            Result.Error(AppException.Download.NotFound(e.message ?: "Download not found"))
        }
    }

    override fun observeDownloadProgress(taskId: String): Flow<DownloadTask> {
        return downloadDao.observeDownload(taskId).map { entity ->
            entity?.let {
                val video = videoDao.getVideoById(it.videoId)?.toVideo()
                    ?: createPlaceholderVideo(it)
                val format = createFormatFromEntity(it)
                it.toDownloadTask(video, format)
            } ?: throw IllegalStateException("Download not found")
        }
    }

    override fun observeDownloadQueue(): Flow<DownloadQueue> {
        return combine(
            downloadDao.getActiveDownloads(),
            downloadDao.getCompletedDownloads(),
            downloadDao.getFailedDownloads()
        ) { active, completed, failed ->
            val activeDownloading = active.filter { it.status == DownloadStatus.DOWNLOADING.name }
            val queued = active.filter { it.status == DownloadStatus.QUEUED.name }
            
            DownloadQueue(
                activeDownloads = activeDownloading.map { toTask(it) },
                queuedDownloads = queued.map { toTask(it) },
                completedDownloads = completed.map { toTask(it) },
                failedDownloads = failed.map { toTask(it) }
            )
        }
    }

    override fun getActiveDownloads(): Flow<List<DownloadTask>> {
        return downloadDao.getActiveDownloads().map { entities ->
            entities.map { toTask(it) }
        }
    }

    override fun getDownloadHistory(): Flow<List<DownloadTask>> {
        return downloadDao.getCompletedDownloads().map { entities ->
            entities.map { toTask(it) }
        }
    }

    override suspend fun isVideoDownloaded(videoId: String): Boolean {
        val download = downloadDao.getDownloadByVideoId(videoId)
        return download?.status == DownloadStatus.COMPLETED.name
    }

    override suspend fun getDownloadForVideo(videoId: String): DownloadTask? {
        val entity = downloadDao.getDownloadByVideoId(videoId) ?: return null
        return toTask(entity)
    }

    override suspend fun clearDownloadHistory(): Result<Unit> {
        return try {
            downloadDao.clearCompletedDownloads()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Storage.DeleteFailed(e.message ?: "Failed to clear history"))
        }
    }

    override suspend fun clearFailedDownloads(): Result<Unit> {
        return try {
            downloadDao.clearFailedDownloads()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Storage.DeleteFailed(e.message ?: "Failed to clear failed"))
        }
    }

    private suspend fun toTask(entity: DownloadEntity): DownloadTask {
        val video = videoDao.getVideoById(entity.videoId)?.toVideo()
            ?: createPlaceholderVideo(entity)
        val format = createFormatFromEntity(entity)
        return entity.toDownloadTask(video, format)
    }

    private fun createFormatFromEntity(entity: DownloadEntity): VideoFormat {
        return VideoFormat(
            formatId = entity.formatId,
            quality = try { VideoQuality.valueOf(entity.quality) } catch (e: Exception) { VideoQuality.QUALITY_720P },
            extension = try { FileExtension.entries.find { it.extension == entity.extension } ?: FileExtension.MP4 } catch (e: Exception) { FileExtension.MP4 },
            fileSize = entity.fileSize,
            width = 0,
            height = 0,
            directUrl = entity.downloadUrl
        )
    }

    private fun createPlaceholderVideo(entity: DownloadEntity): Video {
        return Video(
            id = entity.videoId,
            title = entity.videoTitle,
            description = "",
            thumbnailUrl = entity.videoThumbnail,
            duration = 0,
            uploadedAt = entity.createdAt,
            source = com.antigravity.domain.model.VideoSource.DIRECT_URL,
            channelName = "Unknown"
        )
    }
}
