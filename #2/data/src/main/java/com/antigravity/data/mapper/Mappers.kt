package com.antigravity.data.mapper

import com.antigravity.core.database.entity.DownloadEntity
import com.antigravity.core.database.entity.VideoEntity
import com.antigravity.core.network.dto.PexelsVideoResponse
import com.antigravity.core.network.dto.PixabayVideoResponse
import com.antigravity.domain.model.DownloadStatus
import com.antigravity.domain.model.DownloadTask
import com.antigravity.domain.model.FileExtension
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoCategory
import com.antigravity.domain.model.VideoFormat
import com.antigravity.domain.model.VideoQuality
import com.antigravity.domain.model.VideoSource

// ═══════════════════════════════════════════════════════════════════════════
// Pexels Mappers
// ═══════════════════════════════════════════════════════════════════════════

fun PexelsVideoResponse.toVideo(): Video {
    return Video(
        id = "pexels_$id",
        title = "Pexels Video #$id",
        description = "From Pexels by ${user.name}",
        thumbnailUrl = image,
        previewUrl = videoFiles.firstOrNull { it.quality == "hd" }?.link 
            ?: videoFiles.firstOrNull()?.link,
        duration = duration * 1000L, // convert to milliseconds
        viewCount = 0,
        likeCount = 0,
        uploadedAt = System.currentTimeMillis(),
        source = VideoSource.PEXELS,
        channelName = user.name,
        channelAvatarUrl = null,
        tags = emptyList(),
        category = VideoCategory.OTHER,
        isShort = duration < 60
    )
}

fun PexelsVideoResponse.toFormats(): List<VideoFormat> {
    return videoFiles.mapNotNull { file ->
        val quality = when {
            file.height == null -> null
            file.height >= 2160 -> VideoQuality.QUALITY_4K
            file.height >= 1440 -> VideoQuality.QUALITY_1440P
            file.height >= 1080 -> VideoQuality.QUALITY_1080P
            file.height >= 720 -> VideoQuality.QUALITY_720P
            file.height >= 480 -> VideoQuality.QUALITY_480P
            file.height >= 360 -> VideoQuality.QUALITY_360P
            else -> VideoQuality.QUALITY_240P
        } ?: return@mapNotNull null

        VideoFormat(
            formatId = file.id.toString(),
            quality = quality,
            extension = FileExtension.MP4,
            fileSize = 0, // Pexels doesn't provide file size
            width = file.width ?: 0,
            height = file.height ?: 0,
            fps = file.fps?.toInt() ?: 30,
            hasAudio = true,
            isRecommended = quality == VideoQuality.QUALITY_720P || quality == VideoQuality.QUALITY_1080P,
            directUrl = file.link
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// Pixabay Mappers
// ═══════════════════════════════════════════════════════════════════════════

fun PixabayVideoResponse.toVideo(): Video {
    val tagList = tags.split(", ").map { it.trim() }
    val title = tagList.take(3).joinToString(" ").replaceFirstChar { it.uppercase() }
    
    return Video(
        id = "pixabay_$id",
        title = title.ifEmpty { "Pixabay Video #$id" },
        description = "From Pixabay by $user",
        thumbnailUrl = "https://i.vimeocdn.com/video/${pictureId}_640x360.jpg",
        previewUrl = videos.medium.url,
        duration = duration * 1000L,
        viewCount = views.toLong(),
        likeCount = likes.toLong(),
        uploadedAt = System.currentTimeMillis(),
        source = VideoSource.PIXABAY,
        channelName = user,
        channelAvatarUrl = userImageURL,
        tags = tagList,
        category = detectCategory(tagList),
        isShort = duration < 60
    )
}

fun PixabayVideoResponse.toFormats(): List<VideoFormat> {
    val formats = mutableListOf<VideoFormat>()
    
    videos.large?.let { video ->
        formats.add(
            VideoFormat(
                formatId = "${id}_large",
                quality = VideoQuality.QUALITY_1080P,
                extension = FileExtension.MP4,
                fileSize = video.size,
                width = video.width,
                height = video.height,
                hasAudio = true,
                isRecommended = true,
                directUrl = video.url
            )
        )
    }
    
    formats.add(
        VideoFormat(
            formatId = "${id}_medium",
            quality = VideoQuality.QUALITY_720P,
            extension = FileExtension.MP4,
            fileSize = videos.medium.size,
            width = videos.medium.width,
            height = videos.medium.height,
            hasAudio = true,
            isRecommended = videos.large == null,
            directUrl = videos.medium.url
        )
    )
    
    formats.add(
        VideoFormat(
            formatId = "${id}_small",
            quality = VideoQuality.QUALITY_480P,
            extension = FileExtension.MP4,
            fileSize = videos.small.size,
            width = videos.small.width,
            height = videos.small.height,
            hasAudio = true,
            directUrl = videos.small.url
        )
    )
    
    return formats
}

private fun detectCategory(tags: List<String>): VideoCategory {
    return when {
        tags.any { it.contains("music", ignoreCase = true) } -> VideoCategory.MUSIC
        tags.any { it.contains("nature", ignoreCase = true) || it.contains("animal", ignoreCase = true) } -> VideoCategory.NATURE
        tags.any { it.contains("sport", ignoreCase = true) } -> VideoCategory.SPORTS
        tags.any { it.contains("food", ignoreCase = true) || it.contains("cooking", ignoreCase = true) } -> VideoCategory.FOOD
        tags.any { it.contains("travel", ignoreCase = true) || it.contains("city", ignoreCase = true) } -> VideoCategory.TRAVEL
        tags.any { it.contains("tech", ignoreCase = true) || it.contains("computer", ignoreCase = true) } -> VideoCategory.TECHNOLOGY
        else -> VideoCategory.OTHER
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// Entity Mappers
// ═══════════════════════════════════════════════════════════════════════════

fun Video.toEntity(): VideoEntity {
    return VideoEntity(
        id = id,
        title = title,
        description = description,
        thumbnailUrl = thumbnailUrl,
        previewUrl = previewUrl,
        duration = duration,
        viewCount = viewCount,
        likeCount = likeCount,
        uploadedAt = uploadedAt,
        source = source.name,
        channelName = channelName,
        channelAvatarUrl = channelAvatarUrl,
        tags = tags.joinToString(","),
        category = category.name,
        isShort = isShort,
        isFavorite = isFavorite,
        watchProgress = watchProgress
    )
}

fun VideoEntity.toVideo(): Video {
    return Video(
        id = id,
        title = title,
        description = description,
        thumbnailUrl = thumbnailUrl,
        previewUrl = previewUrl,
        duration = duration,
        viewCount = viewCount,
        likeCount = likeCount,
        uploadedAt = uploadedAt,
        source = VideoSource.valueOf(source),
        channelName = channelName,
        channelAvatarUrl = channelAvatarUrl,
        tags = tags.split(",").filter { it.isNotEmpty() },
        category = VideoCategory.valueOf(category),
        isShort = isShort,
        isFavorite = isFavorite,
        watchProgress = watchProgress
    )
}

fun DownloadTask.toEntity(): DownloadEntity {
    return DownloadEntity(
        id = id,
        videoId = video.id,
        videoTitle = video.title,
        videoThumbnail = video.thumbnailUrl,
        formatId = format.formatId,
        quality = format.quality.name,
        extension = format.extension.extension,
        fileSize = totalBytes,
        downloadUrl = format.directUrl,
        status = status.name,
        progress = progress,
        downloadedBytes = downloadedBytes,
        speed = speed,
        createdAt = createdAt,
        startedAt = startedAt,
        completedAt = completedAt,
        outputPath = outputPath,
        errorMessage = errorMessage,
        retryCount = retryCount
    )
}

fun DownloadEntity.toDownloadTask(video: Video, format: VideoFormat): DownloadTask {
    return DownloadTask(
        id = id,
        video = video,
        format = format,
        status = DownloadStatus.valueOf(status),
        progress = progress,
        downloadedBytes = downloadedBytes,
        totalBytes = fileSize,
        speed = speed,
        createdAt = createdAt,
        startedAt = startedAt,
        completedAt = completedAt,
        outputPath = outputPath,
        errorMessage = errorMessage,
        retryCount = retryCount
    )
}
