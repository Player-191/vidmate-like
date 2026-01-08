package com.antigravity.domain.repository

import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.MediaItem
import com.antigravity.domain.model.MediaType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for local media library operations.
 */
interface MediaRepository {

    /**
     * Get all media items of specified type.
     */
    fun getMediaItems(type: MediaType? = null): Flow<List<MediaItem>>

    /**
     * Get recently played media.
     */
    fun getRecentlyPlayed(limit: Int = 10): Flow<List<MediaItem>>

    /**
     * Get favorite media items.
     */
    fun getFavorites(): Flow<List<MediaItem>>

    /**
     * Get media item by ID.
     */
    suspend fun getMediaById(id: String): Result<MediaItem>

    /**
     * Get media item by file path.
     */
    suspend fun getMediaByPath(path: String): Result<MediaItem>

    /**
     * Add media item to library.
     */
    suspend fun addMedia(item: MediaItem): Result<Unit>

    /**
     * Update media item.
     */
    suspend fun updateMedia(item: MediaItem): Result<Unit>

    /**
     * Toggle favorite status.
     */
    suspend fun toggleFavorite(id: String): Result<Boolean>

    /**
     * Update last played timestamp.
     */
    suspend fun updateLastPlayed(id: String): Result<Unit>

    /**
     * Rename media file.
     */
    suspend fun renameMedia(id: String, newName: String): Result<Unit>

    /**
     * Delete media item and file.
     */
    suspend fun deleteMedia(id: String): Result<Unit>

    /**
     * Get total storage used by media.
     */
    suspend fun getTotalStorageUsed(): Long

    /**
     * Share media file.
     */
    suspend fun shareMedia(id: String): Result<Unit>

    /**
     * Search media items.
     */
    fun searchMedia(query: String): Flow<List<MediaItem>>

    /**
     * Scan device for downloaded media files.
     */
    suspend fun scanForMedia(): Result<Int>
}
