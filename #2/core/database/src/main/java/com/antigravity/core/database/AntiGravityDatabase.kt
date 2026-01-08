package com.antigravity.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.antigravity.core.database.dao.AchievementDao
import com.antigravity.core.database.dao.DownloadDao
import com.antigravity.core.database.dao.MediaDao
import com.antigravity.core.database.dao.UserStatsDao
import com.antigravity.core.database.dao.VideoDao
import com.antigravity.core.database.dao.WatchHistoryDao
import com.antigravity.core.database.entity.AchievementEntity
import com.antigravity.core.database.entity.DownloadEntity
import com.antigravity.core.database.entity.MediaEntity
import com.antigravity.core.database.entity.UserStatsEntity
import com.antigravity.core.database.entity.VideoEntity
import com.antigravity.core.database.entity.WatchHistoryEntity

@Database(
    entities = [
        VideoEntity::class,
        DownloadEntity::class,
        MediaEntity::class,
        WatchHistoryEntity::class,
        UserStatsEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AntiGravityDatabase : RoomDatabase() {
    
    abstract fun videoDao(): VideoDao
    abstract fun downloadDao(): DownloadDao
    abstract fun mediaDao(): MediaDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun userStatsDao(): UserStatsDao
    abstract fun achievementDao(): AchievementDao
    
    companion object {
        const val DATABASE_NAME = "antigravity_database"
    }
}
