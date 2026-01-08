package com.antigravity.domain.usecase

import androidx.paging.PagingData
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoCategory
import com.antigravity.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get trending videos for the home feed.
 */
class GetTrendingVideosUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    operator fun invoke(): Flow<PagingData<Video>> {
        return videoRepository.getTrendingVideos()
    }
}

/**
 * Use case to get videos by category.
 */
class GetVideosByCategoryUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    operator fun invoke(category: VideoCategory): Flow<PagingData<Video>> {
        return videoRepository.getVideosByCategory(category)
    }
}

/**
 * Use case to search videos.
 */
class SearchVideosUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    operator fun invoke(query: String): Flow<PagingData<Video>> {
        return videoRepository.searchVideos(query)
    }
}

/**
 * Use case to get personalized recommendations.
 */
class GetRecommendationsUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    operator fun invoke(): Flow<PagingData<Video>> {
        return videoRepository.getRecommendations()
    }
}

/**
 * Use case to get short-form videos.
 */
class GetShortsUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    operator fun invoke(): Flow<PagingData<Video>> {
        return videoRepository.getShortVideos()
    }
}
