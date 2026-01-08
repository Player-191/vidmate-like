package com.antigravity.domain.model

/**
 * Core video entity representing a video from any source.
 */
data class Video(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val previewUrl: String? = null, // Short preview video URL
    val duration: Long, // Duration in milliseconds
    val viewCount: Long = 0,
    val likeCount: Long = 0,
    val uploadedAt: Long, // Timestamp
    val source: VideoSource,
    val channelName: String,
    val channelAvatarUrl: String? = null,
    val tags: List<String> = emptyList(),
    val category: VideoCategory = VideoCategory.OTHER,
    val isShort: Boolean = false, // For shorts/reels detection
    val isFavorite: Boolean = false,
    val watchProgress: Float = 0f // 0.0 to 1.0
)

/**
 * Video source platforms.
 */
enum class VideoSource(val displayName: String) {
    PEXELS("Pexels"),
    PIXABAY("Pixabay"),
    INTERNET_ARCHIVE("Internet Archive"),
    VIMEO("Vimeo"),
    DIRECT_URL("Direct Link"),
    LOCAL("Local")
}

/**
 * Video categories for organization.
 */
enum class VideoCategory(val displayName: String, val emoji: String) {
    TRENDING("Trending", "🔥"),
    MUSIC("Music", "🎵"),
    EDUCATION("Education", "📚"),
    GAMING("Gaming", "🎮"),
    ENTERTAINMENT("Entertainment", "🎬"),
    SPORTS("Sports", "⚽"),
    NEWS("News", "📰"),
    TECHNOLOGY("Technology", "💻"),
    NATURE("Nature", "🌿"),
    TRAVEL("Travel", "✈️"),
    FOOD("Food", "🍕"),
    COMEDY("Comedy", "😂"),
    SHORTS("Shorts", "📱"),
    OTHER("Other", "📁")
}

/**
 * Extension to detect if video is short-form content.
 */
fun Video.isShortFormContent(): Boolean {
    return duration < 60_000 || isShort // Less than 60 seconds
}
