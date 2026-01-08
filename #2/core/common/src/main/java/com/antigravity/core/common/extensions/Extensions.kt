package com.antigravity.core.common.extensions

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import java.text.DecimalFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Extension functions for common operations.
 */

// ═══════════════════════════════════════════════════════════════════════════
// Context Extensions
// ═══════════════════════════════════════════════════════════════════════════

/**
 * Checks if the device has an active internet connection.
 */
fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

/**
 * Checks if connected to WiFi.
 */
fun Context.isWifiConnected(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
}

/**
 * Shows a toast message.
 */
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

// ═══════════════════════════════════════════════════════════════════════════
// String Extensions
// ═══════════════════════════════════════════════════════════════════════════

/**
 * Validates if the string is a valid URL.
 */
fun String.isValidUrl(): Boolean {
    val urlPattern = Regex(
        """^https?://[^\s<>"{}|\\^`\[\]]+$""",
        RegexOption.IGNORE_CASE
    )
    return urlPattern.matches(this)
}

/**
 * Extracts video ID from common URL patterns.
 */
fun String.extractVideoId(): String? {
    // YouTube patterns
    val youtubePattern = Regex("""(?:youtube\.com/watch\?v=|youtu\.be/)([a-zA-Z0-9_-]{11})""")
    youtubePattern.find(this)?.let { return it.groupValues[1] }
    
    // Vimeo patterns
    val vimeoPattern = Regex("""vimeo\.com/(\d+)""")
    vimeoPattern.find(this)?.let { return it.groupValues[1] }
    
    // Return URL hash as fallback ID
    return this.hashCode().toString()
}

/**
 * Truncates string to specified length with ellipsis.
 */
fun String.truncate(maxLength: Int): String {
    return if (this.length > maxLength) {
        "${this.take(maxLength - 3)}..."
    } else {
        this
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// Number Extensions
// ═══════════════════════════════════════════════════════════════════════════

/**
 * Formats bytes to human-readable size (KB, MB, GB).
 */
fun Long.formatFileSize(): String {
    if (this <= 0) return "0 B"
    
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(this.toDouble()) / Math.log10(1024.0)).toInt()
    
    val formatter = DecimalFormat("#,##0.##")
    return "${formatter.format(this / Math.pow(1024.0, digitGroups.toDouble()))} ${units[digitGroups]}"
}

/**
 * Formats duration in milliseconds to "MM:SS" or "HH:MM:SS".
 */
fun Long.formatDuration(): String {
    val hours = TimeUnit.MILLISECONDS.toHours(this)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(this) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(this) % 60
    
    return if (hours > 0) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
    }
}

/**
 * Formats a number with K, M, B suffixes (e.g., 1.2M views).
 */
fun Long.formatCount(): String {
    return when {
        this >= 1_000_000_000 -> String.format(Locale.getDefault(), "%.1fB", this / 1_000_000_000.0)
        this >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", this / 1_000_000.0)
        this >= 1_000 -> String.format(Locale.getDefault(), "%.1fK", this / 1_000.0)
        else -> this.toString()
    }
}

/**
 * Formats progress percentage.
 */
fun Float.formatProgress(): String {
    return "${(this * 100).toInt()}%"
}

// ═══════════════════════════════════════════════════════════════════════════
// Date Extensions
// ═══════════════════════════════════════════════════════════════════════════

/**
 * Formats timestamp to relative time (e.g., "3 days ago").
 */
fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    
    val seconds = TimeUnit.MILLISECONDS.toSeconds(diff)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    
    return when {
        seconds < 60 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        hours < 24 -> "$hours hours ago"
        days < 7 -> "$days days ago"
        days < 30 -> "${days / 7} weeks ago"
        days < 365 -> "${days / 30} months ago"
        else -> "${days / 365} years ago"
    }
}
