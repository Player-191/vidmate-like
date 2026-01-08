package com.antigravity.domain.usecase

import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.DownloadQueue
import com.antigravity.domain.model.DownloadTask
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoAnalysisResult
import com.antigravity.domain.model.VideoFormat
import com.antigravity.domain.repository.DownloadRepository
import com.antigravity.domain.repository.UserRepository
import com.antigravity.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to analyze a video URL and get available formats.
 */
class AnalyzeVideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    suspend operator fun invoke(url: String): Result<VideoAnalysisResult> {
        return videoRepository.analyzeUrl(url)
    }
}

/**
 * Use case to start a video download.
 */
class StartDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(video: Video, format: VideoFormat): Result<DownloadTask> {
        val result = downloadRepository.startDownload(video, format)
        
        // Update stats on success
        if (result is Result.Success) {
            userRepository.incrementDownloadCount()
            userRepository.addStorageSaved(format.fileSize)
            userRepository.checkAchievements()
        }
        
        return result
    }
}

/**
 * Use case to pause a download.
 */
class PauseDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    suspend operator fun invoke(taskId: String): Result<Unit> {
        return downloadRepository.pauseDownload(taskId)
    }
}

/**
 * Use case to resume a download.
 */
class ResumeDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    suspend operator fun invoke(taskId: String): Result<Unit> {
        return downloadRepository.resumeDownload(taskId)
    }
}

/**
 * Use case to cancel a download.
 */
class CancelDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    suspend operator fun invoke(taskId: String): Result<Unit> {
        return downloadRepository.cancelDownload(taskId)
    }
}

/**
 * Use case to observe the download queue.
 */
class ObserveDownloadQueueUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(): Flow<DownloadQueue> {
        return downloadRepository.observeDownloadQueue()
    }
}

/**
 * Use case to observe a specific download's progress.
 */
class ObserveDownloadProgressUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(taskId: String): Flow<DownloadTask> {
        return downloadRepository.observeDownloadProgress(taskId)
    }
}
