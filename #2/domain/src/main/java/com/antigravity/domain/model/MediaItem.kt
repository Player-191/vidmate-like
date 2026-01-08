package com.antigravity.domain.model

/**
 * Represents a downloaded media file in the library.
 */
data class MediaItem(
    val id: String,
    val title: String,
    val thumbnailPath: String?,
    val filePath: String,
    val fileSize: Long,
    val duration: Long,
    val mediaType: MediaType,
    val quality: VideoQuality?,
    val sourceVideoId: String?, // Original video ID
    val createdAt: Long = System.currentTimeMillis(),
    val lastPlayedAt: Long? = null,
    val playCount: Int = 0,
    val isFavorite: Boolean = false
)

/**
 * Media types for library organization.
 */
enum class MediaType(val displayName: String) {
    VIDEO("Videos"),
    AUDIO("Audio"),
    UNKNOWN("Unknown")
}

/**
 * User statistics for profile/engagement.
 */
data class UserStats(
    val totalDownloads: Int = 0,
    val totalStorageSaved: Long = 0, // in bytes
    val totalWatchTime: Long = 0, // in milliseconds
    val favoriteCount: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: Long = System.currentTimeMillis(),
    val achievements: List<Achievement> = emptyList()
)

/**
 * Achievement/badge for gamification.
 */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val progress: Float = 0f, // 0.0 to 1.0 for progress-based achievements
    val targetValue: Int = 0,
    val currentValue: Int = 0
)

/**
 * Predefined achievements.
 */
object Achievements {
    val FIRST_DOWNLOAD = Achievement(
        id = "first_download",
        title = "First Download",
        description = "Download your first video",
        iconEmoji = "🎉",
        targetValue = 1
    )
    
    val DOWNLOADS_10 = Achievement(
        id = "downloads_10",
        title = "Getting Started",
        description = "Download 10 videos",
        iconEmoji = "📥",
        targetValue = 10
    )
    
    val DOWNLOADS_50 = Achievement(
        id = "downloads_50",
        title = "Collector",
        description = "Download 50 videos",
        iconEmoji = "📦",
        targetValue = 50
    )
    
    val DOWNLOADS_100 = Achievement(
        id = "downloads_100",
        title = "Hoarder",
        description = "Download 100 videos",
        iconEmoji = "🏆",
        targetValue = 100
    )
    
    val STREAK_7 = Achievement(
        id = "streak_7",
        title = "Week Warrior",
        description = "Maintain a 7-day streak",
        iconEmoji = "🔥",
        targetValue = 7
    )
    
    val STREAK_30 = Achievement(
        id = "streak_30",
        title = "Monthly Master",
        description = "Maintain a 30-day streak",
        iconEmoji = "⭐",
        targetValue = 30
    )
    
    val STORAGE_1GB = Achievement(
        id = "storage_1gb",
        title = "Space Saver",
        description = "Save 1GB of videos",
        iconEmoji = "💾",
        targetValue = 1
    )
    
    val STORAGE_10GB = Achievement(
        id = "storage_10gb",
        title = "Digital Library",
        description = "Build a 10GB collection",
        iconEmoji = "📚",
        targetValue = 10
    )
    
    val ALL = listOf(
        FIRST_DOWNLOAD,
        DOWNLOADS_10,
        DOWNLOADS_50,
        DOWNLOADS_100,
        STREAK_7,
        STREAK_30,
        STORAGE_1GB,
        STORAGE_10GB
    )
}
