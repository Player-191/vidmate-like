package com.antigravity.domain.repository

import androidx.paging.PagingData
import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoAnalysisResult
import com.antigravity.domain.model.VideoCategory
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for video operations.
 */
interface VideoRepository {

    /**
     * Get trending videos as a paged flow.
     */
    fun getTrendingVideos(): Flow<PagingData<Video>>

    /**
     * Get videos by category as a paged flow.
     */
    fun getVideosByCategory(category: VideoCategory): Flow<PagingData<Video>>

    /**
     * Search videos with query.
     */
    fun searchVideos(query: String): Flow<PagingData<Video>>

    /**
     * Get short-form videos (Shorts/Reels style).
     */
    fun getShortVideos(): Flow<PagingData<Video>>

    /**
     * Get personalized recommendations based on user history.
     */
    fun getRecommendations(): Flow<PagingData<Video>>

    /**
     * Get video details by ID.
     */
    suspend fun getVideoById(videoId: String): Result<Video>

    /**
     * Analyze URL to extract video metadata and available formats.
     */
    suspend fun analyzeUrl(url: String): Result<VideoAnalysisResult>

    /**
     * Get related videos for a given video.
     */
    suspend fun getRelatedVideos(videoId: String): Result<List<Video>>

    /**
     * Cache videos locally for offline access.
     */
    suspend fun cacheVideos(videos: List<Video>)

    /**
     * Get cached videos.
     */
    fun getCachedVideos(): Flow<List<Video>>
}
