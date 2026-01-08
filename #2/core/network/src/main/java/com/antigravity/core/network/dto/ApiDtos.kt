package com.antigravity.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ═══════════════════════════════════════════════════════════════════════════
// Pexels API DTOs
// ═══════════════════════════════════════════════════════════════════════════

@Serializable
data class PexelsSearchResponse(
    val page: Int,
    @SerialName("per_page") val perPage: Int,
    @SerialName("total_results") val totalResults: Int,
    val url: String? = null,
    val videos: List<PexelsVideoResponse>
)

@Serializable
data class PexelsVideoResponse(
    val id: Int,
    val width: Int,
    val height: Int,
    val url: String,
    val image: String,
    val duration: Int, // seconds
    val user: PexelsUser,
    @SerialName("video_files") val videoFiles: List<PexelsVideoFile>,
    @SerialName("video_pictures") val videoPictures: List<PexelsVideoPicture>
)

@Serializable
data class PexelsUser(
    val id: Int,
    val name: String,
    val url: String
)

@Serializable
data class PexelsVideoFile(
    val id: Int,
    val quality: String, // "hd", "sd", "hls"
    @SerialName("file_type") val fileType: String, // "video/mp4"
    val width: Int?,
    val height: Int?,
    val fps: Double? = null,
    val link: String
)

@Serializable
data class PexelsVideoPicture(
    val id: Int,
    val nr: Int,
    val picture: String
)

// ═══════════════════════════════════════════════════════════════════════════
// Pixabay API DTOs
// ═══════════════════════════════════════════════════════════════════════════

@Serializable
data class PixabaySearchResponse(
    val total: Int,
    val totalHits: Int,
    val hits: List<PixabayVideoResponse>
)

@Serializable
data class PixabayVideoResponse(
    val id: Int,
    val pageURL: String,
    val type: String,
    val tags: String,
    val duration: Int, // seconds
    @SerialName("picture_id") val pictureId: String,
    val videos: PixabayVideoSizes,
    val views: Int,
    val downloads: Int,
    val likes: Int,
    val comments: Int,
    @SerialName("user_id") val userId: Int,
    val user: String,
    val userImageURL: String
)

@Serializable
data class PixabayVideoSizes(
    val large: PixabayVideoFile? = null,
    val medium: PixabayVideoFile,
    val small: PixabayVideoFile,
    val tiny: PixabayVideoFile
)

@Serializable
data class PixabayVideoFile(
    val url: String,
    val width: Int,
    val height: Int,
    val size: Long // bytes
)
