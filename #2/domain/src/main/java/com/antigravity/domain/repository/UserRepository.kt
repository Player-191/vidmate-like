package com.antigravity.domain.repository

import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.Achievement
import com.antigravity.domain.model.UserStats
import com.antigravity.domain.model.Video
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user data, history, and preferences.
 */
interface UserRepository {

    // ═══════════════════════════════════════════════════════════════════
    // Watch History
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Add video to watch history.
     */
    suspend fun addToHistory(video: Video, watchProgress: Float): Result<Unit>

    /**
     * Get watch history.
     */
    fun getWatchHistory(limit: Int = 50): Flow<List<Video>>

    /**
     * Get "Continue Watching" list (partially watched videos).
     */
    fun getContinueWatching(): Flow<List<Video>>

    /**
     * Clear watch history.
     */
    suspend fun clearHistory(): Result<Unit>

    /**
     * Remove video from history.
     */
    suspend fun removeFromHistory(videoId: String): Result<Unit>

    // ═══════════════════════════════════════════════════════════════════
    // Favorites
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Toggle video favorite status.
     */
    suspend fun toggleFavorite(video: Video): Result<Boolean>

    /**
     * Get favorite videos.
     */
    fun getFavorites(): Flow<List<Video>>

    /**
     * Check if video is favorited.
     */
    suspend fun isFavorite(videoId: String): Boolean

    // ═══════════════════════════════════════════════════════════════════
    // Stats & Achievements
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Get user statistics.
     */
    fun getUserStats(): Flow<UserStats>

    /**
     * Update daily streak (call on app open).
     */
    suspend fun updateDailyStreak(): Result<Int>

    /**
     * Increment download count.
     */
    suspend fun incrementDownloadCount(): Result<Unit>

    /**
     * Add to total storage saved.
     */
    suspend fun addStorageSaved(bytes: Long): Result<Unit>

    /**
     * Add watch time.
     */
    suspend fun addWatchTime(milliseconds: Long): Result<Unit>

    /**
     * Get all achievements with progress.
     */
    fun getAchievements(): Flow<List<Achievement>>

    /**
     * Check and unlock achievements.
     */
    suspend fun checkAchievements(): Result<List<Achievement>>

    // ═══════════════════════════════════════════════════════════════════
    // Preferences
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Get default download quality.
     */
    suspend fun getDefaultQuality(): String

    /**
     * Set default download quality.
     */
    suspend fun setDefaultQuality(quality: String): Result<Unit>

    /**
     * Get WiFi-only download preference.
     */
    suspend fun isWifiOnlyDownload(): Boolean

    /**
     * Set WiFi-only download preference.
     */
    suspend fun setWifiOnlyDownload(enabled: Boolean): Result<Unit>

    /**
     * Get dark mode preference.
     */
    fun getDarkModePreference(): Flow<Boolean?>

    /**
     * Set dark mode preference (null = system default).
     */
    suspend fun setDarkModePreference(enabled: Boolean?): Result<Unit>

    /**
     * Get download location path.
     */
    suspend fun getDownloadLocation(): String

    /**
     * Set download location path.
     */
    suspend fun setDownloadLocation(path: String): Result<Unit>
}
