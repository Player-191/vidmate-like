package com.antigravity.data.di

import com.antigravity.data.repository.DownloadRepositoryImpl
import com.antigravity.data.repository.UserRepositoryImpl
import com.antigravity.data.repository.VideoRepositoryImpl
import com.antigravity.domain.repository.DownloadRepository
import com.antigravity.domain.repository.UserRepository
import com.antigravity.domain.repository.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(
        videoRepositoryImpl: VideoRepositoryImpl
    ): VideoRepository

    @Binds
    @Singleton
    abstract fun bindDownloadRepository(
        downloadRepositoryImpl: DownloadRepositoryImpl
    ): DownloadRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository
}

@Module
@InstallIn(SingletonComponent::class)
object ApiKeyModule {

    // TODO: Move these to BuildConfig or secure storage
    @Provides
    @Named("pexels_api_key")
    fun providePexelsApiKey(): String = "" // Add your Pexels API key

    @Provides
    @Named("pixabay_api_key")
    fun providePixabayApiKey(): String = "" // Add your Pixabay API key
}
