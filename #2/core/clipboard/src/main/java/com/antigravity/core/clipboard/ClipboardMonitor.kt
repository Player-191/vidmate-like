package com.antigravity.core.clipboard

import android.content.ClipboardManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Monitors clipboard for video URLs.
 * Detects when user copies a URL and offers to analyze it.
 */
@Singleton
class ClipboardMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val clipboardManager: ClipboardManager by lazy {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    // URL patterns to detect
    private val videoUrlPatterns = listOf(
        // Video file extensions
        Regex("""https?://[^\s]+\.(?:mp4|webm|mkv|avi|m3u8)""", RegexOption.IGNORE_CASE),
        
        // Pexels
        Regex("""https?://(?:www\.)?pexels\.com/video/[^\s]+""", RegexOption.IGNORE_CASE),
        
        // Pixabay
        Regex("""https?://(?:www\.)?pixabay\.com/videos/[^\s]+""", RegexOption.IGNORE_CASE),
        
        // Vimeo
        Regex("""https?://(?:www\.)?vimeo\.com/\d+""", RegexOption.IGNORE_CASE),
        
        // Internet Archive
        Regex("""https?://archive\.org/details/[^\s]+""", RegexOption.IGNORE_CASE),
        
        // Generic video hosting patterns
        Regex("""https?://[^\s]+/video[s]?/[^\s]+""", RegexOption.IGNORE_CASE)
    )

    // Track last processed URL to avoid duplicates
    private var lastProcessedUrl: String? = null

    /**
     * Check clipboard for video URLs.
     * Returns the URL if found and it's new (not processed before).
     */
    fun getVideoUrlFromClipboard(): String? {
        try {
            if (!clipboardManager.hasPrimaryClip()) return null

            val clipData = clipboardManager.primaryClip ?: return null
            if (clipData.itemCount == 0) return null

            val clipText = clipData.getItemAt(0)?.text?.toString() ?: return null

            // Extract URL from clipboard text
            val url = extractVideoUrl(clipText) ?: return null

            // Check if it's a new URL
            if (url == lastProcessedUrl) return null
            
            lastProcessedUrl = url
            return url
        } catch (e: Exception) {
            // Security exceptions on some devices
            return null
        }
    }

    /**
     * Extract video URL from text using patterns.
     */
    private fun extractVideoUrl(text: String): String? {
        for (pattern in videoUrlPatterns) {
            pattern.find(text)?.let { match ->
                return match.value
            }
        }

        // Fallback: check if the entire text is a valid URL
        if (text.startsWith("http://") || text.startsWith("https://")) {
            val urlPattern = Regex("""https?://[^\s<>"{}|\\^`\[\]]+""")
            urlPattern.find(text)?.let {
                return it.value
            }
        }

        return null
    }

    /**
     * Clear the last processed URL.
     * Call this when user dismisses the clipboard banner.
     */
    fun clearLastProcessedUrl() {
        lastProcessedUrl = null
    }

    /**
     * Check if a URL is a supported video URL.
     */
    fun isVideoUrl(url: String): Boolean {
        return videoUrlPatterns.any { it.containsMatchIn(url) }
    }

    /**
     * Get the source type from a URL.
     */
    fun getSourceFromUrl(url: String): VideoUrlSource {
        return when {
            url.contains("pexels.com") -> VideoUrlSource.PEXELS
            url.contains("pixabay.com") -> VideoUrlSource.PIXABAY
            url.contains("vimeo.com") -> VideoUrlSource.VIMEO
            url.contains("archive.org") -> VideoUrlSource.INTERNET_ARCHIVE
            url.matches(Regex(""".*\.(?:mp4|webm|mkv|avi|m3u8)$""", RegexOption.IGNORE_CASE)) -> VideoUrlSource.DIRECT
            else -> VideoUrlSource.UNKNOWN
        }
    }
}

/**
 * Source types for video URLs.
 */
enum class VideoUrlSource {
    PEXELS,
    PIXABAY,
    VIMEO,
    INTERNET_ARCHIVE,
    DIRECT,
    UNKNOWN
}
