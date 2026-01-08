package com.antigravity.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.antigravity.core.database.entity.AchievementEntity
import com.antigravity.core.database.entity.MediaEntity
import com.antigravity.core.database.entity.UserStatsEntity
import com.antigravity.core.database.entity.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {

    @Query("SELECT * FROM media ORDER BY createdAt DESC")
    fun getAllMedia(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media WHERE mediaType = :type ORDER BY createdAt DESC")
    fun getMediaByType(type: String): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media WHERE isFavorite = 1 ORDER BY lastPlayedAt DESC")
    fun getFavoriteMedia(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media WHERE lastPlayedAt IS NOT NULL ORDER BY lastPlayedAt DESC LIMIT :limit")
    fun getRecentlyPlayed(limit: Int): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media WHERE id = :mediaId")
    suspend fun getMediaById(mediaId: String): MediaEntity?

    @Query("SELECT * FROM media WHERE filePath = :path")
    suspend fun getMediaByPath(path: String): MediaEntity?

    @Query("SELECT * FROM media WHERE title LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchMedia(query: String): Flow<List<MediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity)

    @Update
    suspend fun updateMedia(media: MediaEntity)

    @Query("UPDATE media SET isFavorite = NOT isFavorite WHERE id = :mediaId")
    suspend fun toggleFavorite(mediaId: String)

    @Query("UPDATE media SET lastPlayedAt = :timestamp, playCount = playCount + 1 WHERE id = :mediaId")
    suspend fun updateLastPlayed(mediaId: String, timestamp: Long)

    @Query("DELETE FROM media WHERE id = :mediaId")
    suspend fun deleteMedia(mediaId: String)

    @Query("SELECT SUM(fileSize) FROM media")
    suspend fun getTotalStorageUsed(): Long?
}

@Dao
interface WatchHistoryDao {

    @Query("SELECT * FROM watch_history ORDER BY lastWatchedAt DESC LIMIT :limit")
    fun getWatchHistory(limit: Int): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE watchProgress > 0 AND watchProgress < 0.9 ORDER BY lastWatchedAt DESC")
    fun getContinueWatching(): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE videoId = :videoId")
    suspend fun getHistoryEntry(videoId: String): WatchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entry: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE videoId = :videoId")
    suspend fun deleteEntry(videoId: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearHistory()
}

@Dao
interface UserStatsDao {

    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsSync(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(stats: UserStatsEntity)

    @Query("UPDATE user_stats SET totalDownloads = totalDownloads + 1 WHERE id = 1")
    suspend fun incrementDownloads()

    @Query("UPDATE user_stats SET totalStorageSaved = totalStorageSaved + :bytes WHERE id = 1")
    suspend fun addStorageSaved(bytes: Long)

    @Query("UPDATE user_stats SET totalWatchTime = totalWatchTime + :millis WHERE id = 1")
    suspend fun addWatchTime(millis: Long)

    @Query("UPDATE user_stats SET currentStreak = :streak, longestStreak = CASE WHEN :streak > longestStreak THEN :streak ELSE longestStreak END, lastActiveDate = :date WHERE id = 1")
    suspend fun updateStreak(streak: Int, date: Long)
}

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE id = :achievementId")
    suspend fun getAchievementById(achievementId: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :timestamp WHERE id = :achievementId")
    suspend fun unlockAchievement(achievementId: String, timestamp: Long)

    @Query("UPDATE achievements SET currentValue = :value WHERE id = :achievementId")
    suspend fun updateProgress(achievementId: String, value: Int)
}
