package com.antigravity.core.database.di

import android.content.Context
import androidx.room.Room
import com.antigravity.core.database.AntiGravityDatabase
import com.antigravity.core.database.dao.AchievementDao
import com.antigravity.core.database.dao.DownloadDao
import com.antigravity.core.database.dao.MediaDao
import com.antigravity.core.database.dao.UserStatsDao
import com.antigravity.core.database.dao.VideoDao
import com.antigravity.core.database.dao.WatchHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AntiGravityDatabase {
        return Room.databaseBuilder(
            context,
            AntiGravityDatabase::class.java,
            AntiGravityDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideVideoDao(database: AntiGravityDatabase): VideoDao {
        return database.videoDao()
    }

    @Provides
    fun provideDownloadDao(database: AntiGravityDatabase): DownloadDao {
        return database.downloadDao()
    }

    @Provides
    fun provideMediaDao(database: AntiGravityDatabase): MediaDao {
        return database.mediaDao()
    }

    @Provides
    fun provideWatchHistoryDao(database: AntiGravityDatabase): WatchHistoryDao {
        return database.watchHistoryDao()
    }

    @Provides
    fun provideUserStatsDao(database: AntiGravityDatabase): UserStatsDao {
        return database.userStatsDao()
    }

    @Provides
    fun provideAchievementDao(database: AntiGravityDatabase): AchievementDao {
        return database.achievementDao()
    }
}
