package com.antigravity.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for cached videos.
 */
@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val previewUrl: String?,
    val duration: Long, // milliseconds
    val viewCount: Long,
    val likeCount: Long,
    val uploadedAt: Long,
    val source: String, // VideoSource enum name
    val channelName: String,
    val channelAvatarUrl: String?,
    val tags: String, // comma-separated
    val category: String,
    val isShort: Boolean,
    val isFavorite: Boolean = false,
    val watchProgress: Float = 0f,
    val cachedAt: Long = System.currentTimeMillis()
)

/**
 * Room entity for download tasks.
 */
@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val videoTitle: String,
    val videoThumbnail: String,
    val formatId: String,
    val quality: String,
    val extension: String,
    val fileSize: Long,
    val downloadUrl: String,
    val status: String, // DownloadStatus enum name
    val progress: Float,
    val downloadedBytes: Long,
    val speed: Long,
    val createdAt: Long,
    val startedAt: Long?,
    val completedAt: Long?,
    val outputPath: String?,
    val errorMessage: String?,
    val retryCount: Int = 0
)

/**
 * Room entity for local media library.
 */
@Entity(tableName = "media")
data class MediaEntity(
    @PrimaryKey val id: String,
    val title: String,
    val thumbnailPath: String?,
    val filePath: String,
    val fileSize: Long,
    val duration: Long,
    val mediaType: String, // MediaType enum name
    val quality: String?,
    val sourceVideoId: String?,
    val createdAt: Long,
    val lastPlayedAt: Long?,
    val playCount: Int = 0,
    val isFavorite: Boolean = false
)

/**
 * Room entity for watch history.
 */
@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val videoId: String,
    val watchProgress: Float,
    val lastWatchedAt: Long = System.currentTimeMillis()
)

/**
 * Room entity for user statistics.
 */
@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1, // Single row
    val totalDownloads: Int = 0,
    val totalStorageSaved: Long = 0,
    val totalWatchTime: Long = 0,
    val favoriteCount: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: Long = System.currentTimeMillis()
)

/**
 * Room entity for achievements.
 */
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val currentValue: Int = 0
)
