package com.antigravity.domain.model

/**
 * Available video format for download.
 */
data class VideoFormat(
    val formatId: String,
    val quality: VideoQuality,
    val extension: FileExtension,
    val fileSize: Long, // in bytes
    val width: Int,
    val height: Int,
    val fps: Int = 30,
    val bitrate: Long = 0, // in bps
    val hasAudio: Boolean = true,
    val isRecommended: Boolean = false,
    val directUrl: String
)

/**
 * Video quality levels.
 */
enum class VideoQuality(val label: String, val resolution: String) {
    QUALITY_4K("4K Ultra HD", "2160p"),
    QUALITY_1440P("2K QHD", "1440p"),
    QUALITY_1080P("Full HD", "1080p"),
    QUALITY_720P("HD", "720p"),
    QUALITY_480P("SD", "480p"),
    QUALITY_360P("Low", "360p"),
    QUALITY_240P("Very Low", "240p"),
    AUDIO_ONLY("Audio Only", "mp3")
}

/**
 * Supported file extensions.
 */
enum class FileExtension(val extension: String, val mimeType: String) {
    MP4("mp4", "video/mp4"),
    WEBM("webm", "video/webm"),
    MKV("mkv", "video/x-matroska"),
    AVI("avi", "video/x-msvideo"),
    MP3("mp3", "audio/mpeg"),
    M4A("m4a", "audio/mp4"),
    WAV("wav", "audio/wav"),
    UNKNOWN("", "application/octet-stream")
}

/**
 * Result of video analysis containing all available formats.
 */
data class VideoAnalysisResult(
    val video: Video,
    val formats: List<VideoFormat>,
    val recommendedFormat: VideoFormat? = formats.firstOrNull { it.isRecommended },
    val audioFormats: List<VideoFormat> = formats.filter { it.quality == VideoQuality.AUDIO_ONLY }
) {
    /**
     * Get formats grouped by quality.
     */
    fun getFormatsByQuality(): Map<VideoQuality, List<VideoFormat>> {
        return formats.groupBy { it.quality }
    }
    
    /**
     * Get best quality format.
     */
    fun getBestQuality(): VideoFormat? {
        return formats.maxByOrNull { it.height }
    }
    
    /**
     * Get smallest file size format above specified quality.
     */
    fun getSmallestAboveQuality(minQuality: VideoQuality = VideoQuality.QUALITY_480P): VideoFormat? {
        return formats
            .filter { it.quality.ordinal <= minQuality.ordinal }
            .minByOrNull { it.fileSize }
    }
}
