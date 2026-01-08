package com.antigravity.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.antigravity.core.common.result.AppException
import com.antigravity.core.common.result.Result
import com.antigravity.core.database.dao.AchievementDao
import com.antigravity.core.database.dao.UserStatsDao
import com.antigravity.core.database.dao.VideoDao
import com.antigravity.core.database.dao.WatchHistoryDao
import com.antigravity.core.database.entity.AchievementEntity
import com.antigravity.core.database.entity.UserStatsEntity
import com.antigravity.core.database.entity.WatchHistoryEntity
import com.antigravity.data.mapper.toEntity
import com.antigravity.data.mapper.toVideo
import com.antigravity.domain.model.Achievement
import com.antigravity.domain.model.Achievements
import com.antigravity.domain.model.UserStats
import com.antigravity.domain.model.Video
import com.antigravity.domain.repository.UserRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userStatsDao: UserStatsDao,
    private val watchHistoryDao: WatchHistoryDao,
    private val achievementDao: AchievementDao,
    private val videoDao: VideoDao
) : UserRepository {

    private object PreferencesKeys {
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_download")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DOWNLOAD_LOCATION = stringPreferencesKey("download_location")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    init {
        // Initialize stats on first use
        kotlinx.coroutines.runBlocking {
            if (userStatsDao.getUserStatsSync() == null) {
                userStatsDao.insertOrUpdate(UserStatsEntity())
            }
            // Initialize achievements
            Achievements.ALL.forEach { achievement ->
                if (achievementDao.getAchievementById(achievement.id) == null) {
                    achievementDao.insertAchievement(AchievementEntity(id = achievement.id))
                }
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // Watch History
    // ═══════════════════════════════════════════════════════════════════

    override suspend fun addToHistory(video: Video, watchProgress: Float): Result<Unit> {
        return try {
            // Cache video if not already
            videoDao.insertVideo(video.copy(watchProgress = watchProgress).toEntity())
            
            // Add to watch history
            watchHistoryDao.insertOrUpdate(
                WatchHistoryEntity(
                    videoId = video.id,
                    watchProgress = watchProgress,
                    lastWatchedAt = System.currentTimeMillis()
                )
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to save history"))
        }
    }

    override fun getWatchHistory(limit: Int): Flow<List<Video>> {
        return watchHistoryDao.getWatchHistory(limit).map { entries ->
            entries.mapNotNull { entry ->
                videoDao.getVideoById(entry.videoId)?.toVideo()
            }
        }
    }

    override fun getContinueWatching(): Flow<List<Video>> {
        return watchHistoryDao.getContinueWatching().map { entries ->
            entries.mapNotNull { entry ->
                videoDao.getVideoById(entry.videoId)?.toVideo()?.copy(
                    watchProgress = entry.watchProgress
                )
            }
        }
    }

    override suspend fun clearHistory(): Result<Unit> {
        return try {
            watchHistoryDao.clearHistory()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to clear history"))
        }
    }

    override suspend fun removeFromHistory(videoId: String): Result<Unit> {
        return try {
            watchHistoryDao.deleteEntry(videoId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to remove from history"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // Favorites
    // ═══════════════════════════════════════════════════════════════════

    override suspend fun toggleFavorite(video: Video): Result<Boolean> {
        return try {
            // Ensure video is cached
            val existingVideo = videoDao.getVideoById(video.id)
            val newFavoriteState = !(existingVideo?.isFavorite ?: false)
            
            if (existingVideo == null) {
                videoDao.insertVideo(video.copy(isFavorite = true).toEntity())
            } else {
                videoDao.updateFavorite(video.id, newFavoriteState)
            }
            
            Result.Success(newFavoriteState)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to toggle favorite"))
        }
    }

    override fun getFavorites(): Flow<List<Video>> {
        return videoDao.getFavoriteVideos().map { entities ->
            entities.map { it.toVideo() }
        }
    }

    override suspend fun isFavorite(videoId: String): Boolean {
        return videoDao.getVideoById(videoId)?.isFavorite ?: false
    }

    // ═══════════════════════════════════════════════════════════════════
    // Stats & Achievements
    // ═══════════════════════════════════════════════════════════════════

    override fun getUserStats(): Flow<UserStats> {
        return userStatsDao.getUserStats().map { entity ->
            entity?.toUserStats() ?: UserStats()
        }
    }

    override suspend fun updateDailyStreak(): Result<Int> {
        return try {
            val stats = userStatsDao.getUserStatsSync() ?: UserStatsEntity()
            val today = getStartOfDay(System.currentTimeMillis())
            val lastActive = getStartOfDay(stats.lastActiveDate)
            
            val newStreak = when {
                today == lastActive -> stats.currentStreak // Same day
                today - lastActive == 86400000L -> stats.currentStreak + 1 // Consecutive day
                else -> 1 // Streak broken
            }
            
            userStatsDao.updateStreak(newStreak, System.currentTimeMillis())
            
            // Check streak achievements
            checkAchievements()
            
            Result.Success(newStreak)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to update streak"))
        }
    }

    override suspend fun incrementDownloadCount(): Result<Unit> {
        return try {
            userStatsDao.incrementDownloads()
            checkAchievements()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to increment count"))
        }
    }

    override suspend fun addStorageSaved(bytes: Long): Result<Unit> {
        return try {
            userStatsDao.addStorageSaved(bytes)
            checkAchievements()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to add storage"))
        }
    }

    override suspend fun addWatchTime(milliseconds: Long): Result<Unit> {
        return try {
            userStatsDao.addWatchTime(milliseconds)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to add watch time"))
        }
    }

    override fun getAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { entities ->
            Achievements.ALL.map { achievement ->
                val entity = entities.find { it.id == achievement.id }
                achievement.copy(
                    isUnlocked = entity?.isUnlocked ?: false,
                    unlockedAt = entity?.unlockedAt,
                    currentValue = entity?.currentValue ?: 0
                )
            }
        }
    }

    override suspend fun checkAchievements(): Result<List<Achievement>> {
        return try {
            val stats = userStatsDao.getUserStatsSync() ?: return Result.Success(emptyList())
            val unlocked = mutableListOf<Achievement>()
            val now = System.currentTimeMillis()

            // Check download achievements
            if (stats.totalDownloads >= 1) {
                unlockAchievement(Achievements.FIRST_DOWNLOAD.id, 1, now)?.let { unlocked.add(it) }
            }
            if (stats.totalDownloads >= 10) {
                unlockAchievement(Achievements.DOWNLOADS_10.id, 10, now)?.let { unlocked.add(it) }
            }
            if (stats.totalDownloads >= 50) {
                unlockAchievement(Achievements.DOWNLOADS_50.id, 50, now)?.let { unlocked.add(it) }
            }
            if (stats.totalDownloads >= 100) {
                unlockAchievement(Achievements.DOWNLOADS_100.id, 100, now)?.let { unlocked.add(it) }
            }

            // Check streak achievements
            if (stats.currentStreak >= 7) {
                unlockAchievement(Achievements.STREAK_7.id, 7, now)?.let { unlocked.add(it) }
            }
            if (stats.currentStreak >= 30) {
                unlockAchievement(Achievements.STREAK_30.id, 30, now)?.let { unlocked.add(it) }
            }

            // Check storage achievements (convert bytes to GB)
            val storageGB = stats.totalStorageSaved / (1024 * 1024 * 1024)
            if (storageGB >= 1) {
                unlockAchievement(Achievements.STORAGE_1GB.id, 1, now)?.let { unlocked.add(it) }
            }
            if (storageGB >= 10) {
                unlockAchievement(Achievements.STORAGE_10GB.id, 10, now)?.let { unlocked.add(it) }
            }

            Result.Success(unlocked)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to check achievements"))
        }
    }

    private suspend fun unlockAchievement(id: String, value: Int, timestamp: Long): Achievement? {
        val existing = achievementDao.getAchievementById(id)
        return if (existing?.isUnlocked != true) {
            achievementDao.unlockAchievement(id, timestamp)
            achievementDao.updateProgress(id, value)
            Achievements.ALL.find { it.id == id }?.copy(isUnlocked = true, unlockedAt = timestamp)
        } else null
    }

    // ═══════════════════════════════════════════════════════════════════
    // Preferences
    // ═══════════════════════════════════════════════════════════════════

    override suspend fun getDefaultQuality(): String {
        return context.dataStore.data.first()[PreferencesKeys.DEFAULT_QUALITY] ?: "720p"
    }

    override suspend fun setDefaultQuality(quality: String): Result<Unit> {
        return try {
            context.dataStore.edit { it[PreferencesKeys.DEFAULT_QUALITY] = quality }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to save preference"))
        }
    }

    override suspend fun isWifiOnlyDownload(): Boolean {
        return context.dataStore.data.first()[PreferencesKeys.WIFI_ONLY] ?: false
    }

    override suspend fun setWifiOnlyDownload(enabled: Boolean): Result<Unit> {
        return try {
            context.dataStore.edit { it[PreferencesKeys.WIFI_ONLY] = enabled }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to save preference"))
        }
    }

    override fun getDarkModePreference(): Flow<Boolean?> {
        return context.dataStore.data.map { preferences ->
            if (preferences.contains(PreferencesKeys.DARK_MODE)) {
                preferences[PreferencesKeys.DARK_MODE]
            } else null
        }
    }

    override suspend fun setDarkModePreference(enabled: Boolean?): Result<Unit> {
        return try {
            context.dataStore.edit { preferences ->
                if (enabled != null) {
                    preferences[PreferencesKeys.DARK_MODE] = enabled
                } else {
                    preferences.remove(PreferencesKeys.DARK_MODE)
                }
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to save preference"))
        }
    }

    override suspend fun getDownloadLocation(): String {
        return context.dataStore.data.first()[PreferencesKeys.DOWNLOAD_LOCATION] ?: "Movies"
    }

    override suspend fun setDownloadLocation(path: String): Result<Unit> {
        return try {
            context.dataStore.edit { it[PreferencesKeys.DOWNLOAD_LOCATION] = path }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppException.Database.WriteFailed(e.message ?: "Failed to save preference"))
        }
    }

    // Helpers
    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun UserStatsEntity.toUserStats(): UserStats {
        return UserStats(
            totalDownloads = totalDownloads,
            totalStorageSaved = totalStorageSaved,
            totalWatchTime = totalWatchTime,
            favoriteCount = favoriteCount,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastActiveDate = lastActiveDate
        )
    }
}
