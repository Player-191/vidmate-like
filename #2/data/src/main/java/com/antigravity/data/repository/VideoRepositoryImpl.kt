package com.antigravity.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.antigravity.core.common.result.AppException
import com.antigravity.core.common.result.Result
import com.antigravity.core.database.dao.VideoDao
import com.antigravity.core.network.api.PexelsApiService
import com.antigravity.core.network.api.PixabayApiService
import com.antigravity.data.mapper.toEntity
import com.antigravity.data.mapper.toFormats
import com.antigravity.data.mapper.toVideo
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoAnalysisResult
import com.antigravity.domain.model.VideoCategory
import com.antigravity.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class VideoRepositoryImpl @Inject constructor(
    private val pexelsApi: PexelsApiService,
    private val pixabayApi: PixabayApiService,
    private val videoDao: VideoDao,
    @Named("pexels_api_key") private val pexelsApiKey: String,
    @Named("pixabay_api_key") private val pixabayApiKey: String
) : VideoRepository {

    override fun getTrendingVideos(): Flow<PagingData<Video>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { TrendingPagingSource(pexelsApi, pixabayApi, pexelsApiKey, pixabayApiKey) }
        ).flow
    }

    override fun getVideosByCategory(category: VideoCategory): Flow<PagingData<Video>> {
        return Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 5),
            pagingSourceFactory = { 
                SearchPagingSource(
                    pexelsApi, 
                    pixabayApi, 
                    pexelsApiKey, 
                    pixabayApiKey,
                    query = category.displayName
                ) 
            }
        ).flow
    }

    override fun searchVideos(query: String): Flow<PagingData<Video>> {
        return Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 5),
            pagingSourceFactory = { 
                SearchPagingSource(pexelsApi, pixabayApi, pexelsApiKey, pixabayApiKey, query) 
            }
        ).flow
    }

    override fun getShortVideos(): Flow<PagingData<Video>> {
        return Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 5),
            pagingSourceFactory = { 
                ShortsPagingSource(pexelsApi, pixabayApi, pexelsApiKey, pixabayApiKey) 
            }
        ).flow
    }

    override fun getRecommendations(): Flow<PagingData<Video>> {
        // For now, return trending as recommendations
        return getTrendingVideos()
    }

    override suspend fun getVideoById(videoId: String): Result<Video> {
        return try {
            // First check local cache
            val cachedVideo = videoDao.getVideoById(videoId)
            if (cachedVideo != null) {
                return Result.Success(cachedVideo.toVideo())
            }

            // Fetch from API based on ID prefix
            when {
                videoId.startsWith("pexels_") -> {
                    val id = videoId.removePrefix("pexels_").toIntOrNull() ?: return Result.Error(
                        AppException.Video.NotFound("Invalid video ID")
                    )
                    val response = pexelsApi.getVideoById(pexelsApiKey, id)
                    val video = response.toVideo()
                    videoDao.insertVideo(video.toEntity())
                    Result.Success(video)
                }
                videoId.startsWith("pixabay_") -> {
                    val id = videoId.removePrefix("pixabay_").toIntOrNull() ?: return Result.Error(
                        AppException.Video.NotFound("Invalid video ID")
                    )
                    val response = pixabayApi.getVideoById(pixabayApiKey, id)
                    val video = response.hits.firstOrNull()?.toVideo() ?: return Result.Error(
                        AppException.Video.NotFound("Video not found")
                    )
                    videoDao.insertVideo(video.toEntity())
                    Result.Success(video)
                }
                else -> Result.Error(AppException.Video.NotFound("Unknown video source"))
            }
        } catch (e: Exception) {
            Result.Error(AppException.Network.Unknown(e.message ?: "Failed to fetch video"))
        }
    }

    override suspend fun analyzeUrl(url: String): Result<VideoAnalysisResult> {
        return try {
            // For direct URLs, create a simple format
            when {
                url.contains("pexels.com") -> {
                    val videoId = extractPexelsId(url)
                    if (videoId != null) {
                        val response = pexelsApi.getVideoById(pexelsApiKey, videoId)
                        val video = response.toVideo()
                        val formats = response.toFormats()
                        Result.Success(VideoAnalysisResult(video, formats))
                    } else {
                        Result.Error(AppException.Video.InvalidUrl("Could not extract Pexels video ID"))
                    }
                }
                url.contains("pixabay.com") -> {
                    val videoId = extractPixabayId(url)
                    if (videoId != null) {
                        val response = pixabayApi.getVideoById(pixabayApiKey, videoId)
                        val hit = response.hits.firstOrNull() ?: return Result.Error(
                            AppException.Video.NotFound("Video not found")
                        )
                        val video = hit.toVideo()
                        val formats = hit.toFormats()
                        Result.Success(VideoAnalysisResult(video, formats))
                    } else {
                        Result.Error(AppException.Video.InvalidUrl("Could not extract Pixabay video ID"))
                    }
                }
                else -> {
                    // For direct video URLs, create a basic analysis
                    Result.Error(AppException.Video.UnsupportedFormat("URL analysis not supported for this source"))
                }
            }
        } catch (e: Exception) {
            Result.Error(AppException.Video.ExtractionFailed(e.message ?: "Failed to analyze URL"))
        }
    }

    override suspend fun getRelatedVideos(videoId: String): Result<List<Video>> {
        return try {
            val response = pexelsApi.getPopularVideos(pexelsApiKey, page = 1, perPage = 10)
            val videos = response.videos.map { it.toVideo() }
            Result.Success(videos)
        } catch (e: Exception) {
            Result.Error(AppException.Network.Unknown(e.message ?: "Failed to fetch related videos"))
        }
    }

    override suspend fun cacheVideos(videos: List<Video>) {
        videoDao.insertVideos(videos.map { it.toEntity() })
    }

    override fun getCachedVideos(): Flow<List<Video>> {
        return videoDao.getAllVideos().map { entities ->
            entities.map { it.toVideo() }
        }
    }

    private fun extractPexelsId(url: String): Int? {
        val regex = Regex("""pexels\.com/video/[^/]+-(\d+)""")
        return regex.find(url)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun extractPixabayId(url: String): Int? {
        val regex = Regex("""pixabay\.com/videos/[^/]+-(\d+)""")
        return regex.find(url)?.groupValues?.get(1)?.toIntOrNull()
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// Paging Sources
// ═══════════════════════════════════════════════════════════════════════════

private class TrendingPagingSource(
    private val pexelsApi: PexelsApiService,
    private val pixabayApi: PixabayApiService,
    private val pexelsApiKey: String,
    private val pixabayApiKey: String
) : PagingSource<Int, Video>() {

    override fun getRefreshKey(state: PagingState<Int, Video>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val page = params.key ?: 1
        
        return try {
            val videos = mutableListOf<Video>()
            
            // Fetch from Pexels
            try {
                val pexelsResponse = pexelsApi.getPopularVideos(pexelsApiKey, page, params.loadSize / 2)
                videos.addAll(pexelsResponse.videos.map { it.toVideo() })
            } catch (e: Exception) {
                // Continue even if one API fails
            }
            
            // Fetch from Pixabay
            try {
                val pixabayResponse = pixabayApi.searchVideos(pixabayApiKey, page = page, perPage = params.loadSize / 2)
                videos.addAll(pixabayResponse.hits.map { it.toVideo() })
            } catch (e: Exception) {
                // Continue even if one API fails
            }
            
            // Shuffle to mix sources
            videos.shuffle()
            
            LoadResult.Page(
                data = videos,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (videos.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}

private class SearchPagingSource(
    private val pexelsApi: PexelsApiService,
    private val pixabayApi: PixabayApiService,
    private val pexelsApiKey: String,
    private val pixabayApiKey: String,
    private val query: String
) : PagingSource<Int, Video>() {

    override fun getRefreshKey(state: PagingState<Int, Video>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val page = params.key ?: 1
        
        return try {
            val videos = mutableListOf<Video>()
            
            try {
                val pexelsResponse = pexelsApi.searchVideos(pexelsApiKey, query, page, params.loadSize / 2)
                videos.addAll(pexelsResponse.videos.map { it.toVideo() })
            } catch (_: Exception) {}
            
            try {
                val pixabayResponse = pixabayApi.searchVideos(pixabayApiKey, query, page, params.loadSize / 2)
                videos.addAll(pixabayResponse.hits.map { it.toVideo() })
            } catch (_: Exception) {}
            
            LoadResult.Page(
                data = videos,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (videos.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}

private class ShortsPagingSource(
    private val pexelsApi: PexelsApiService,
    private val pixabayApi: PixabayApiService,
    private val pexelsApiKey: String,
    private val pixabayApiKey: String
) : PagingSource<Int, Video>() {

    override fun getRefreshKey(state: PagingState<Int, Video>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Video> {
        val page = params.key ?: 1
        
        return try {
            val videos = mutableListOf<Video>()
            
            try {
                val pexelsResponse = pexelsApi.getPopularVideos(
                    pexelsApiKey, page, params.loadSize, maxDuration = 60
                )
                videos.addAll(pexelsResponse.videos.map { it.toVideo() })
            } catch (_: Exception) {}
            
            LoadResult.Page(
                data = videos.filter { it.isShort },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (videos.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
