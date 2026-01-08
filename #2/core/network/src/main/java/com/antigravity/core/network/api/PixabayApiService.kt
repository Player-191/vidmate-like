package com.antigravity.core.network.api

import com.antigravity.core.network.dto.PixabaySearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Pixabay Video API Service.
 * Documentation: https://pixabay.com/api/docs/
 */
interface PixabayApiService {

    companion object {
        const val BASE_URL = "https://pixabay.com/api/"
    }

    /**
     * Search videos.
     */
    @GET("videos/")
    suspend fun searchVideos(
        @Query("key") apiKey: String,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("lang") lang: String = "en",
        @Query("video_type") videoType: String = "all", // all, film, animation
        @Query("category") category: String? = null,
        @Query("min_width") minWidth: Int? = null,
        @Query("min_height") minHeight: Int? = null,
        @Query("editors_choice") editorsChoice: Boolean? = null,
        @Query("safesearch") safeSearch: Boolean = true,
        @Query("order") order: String = "popular" // popular, latest
    ): PixabaySearchResponse

    /**
     * Get videos by ID.
     */
    @GET("videos/")
    suspend fun getVideoById(
        @Query("key") apiKey: String,
        @Query("id") videoId: Int
    ): PixabaySearchResponse
}
