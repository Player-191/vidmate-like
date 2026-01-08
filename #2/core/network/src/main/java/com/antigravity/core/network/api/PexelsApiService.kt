package com.antigravity.core.network.api

import com.antigravity.core.network.dto.PexelsSearchResponse
import com.antigravity.core.network.dto.PexelsVideoResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Pexels Video API Service.
 * Documentation: https://www.pexels.com/api/documentation/
 */
interface PexelsApiService {

    companion object {
        const val BASE_URL = "https://api.pexels.com/"
    }

    /**
     * Get popular videos.
     */
    @GET("videos/popular")
    suspend fun getPopularVideos(
        @Header("Authorization") apiKey: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("min_width") minWidth: Int? = null,
        @Query("min_height") minHeight: Int? = null,
        @Query("min_duration") minDuration: Int? = null,
        @Query("max_duration") maxDuration: Int? = null
    ): PexelsSearchResponse

    /**
     * Search videos by query.
     */
    @GET("videos/search")
    suspend fun searchVideos(
        @Header("Authorization") apiKey: String,
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("orientation") orientation: String? = null, // landscape, portrait, square
        @Query("size") size: String? = null, // large, medium, small
        @Query("locale") locale: String? = null
    ): PexelsSearchResponse

    /**
     * Get video by ID.
     */
    @GET("videos/videos/{id}")
    suspend fun getVideoById(
        @Header("Authorization") apiKey: String,
        @Path("id") videoId: Int
    ): PexelsVideoResponse
}
