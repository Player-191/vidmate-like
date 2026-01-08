package com.antigravity.core.common.result

/**
 * Sealed class representing all possible app exceptions.
 * Provides user-friendly messages and categorization.
 */
sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    // ═══════════════════════════════════════════════════════════════════
    // Network Errors
    // ═══════════════════════════════════════════════════════════════════
    
    data object NoInternet : AppException("No internet connection available")
    
    data object ServerError : AppException("Server is temporarily unavailable")
    
    data object Timeout : AppException("Request timed out")
    
    data class HttpError(val code: Int, val errorMessage: String) : 
        AppException("HTTP Error $code: $errorMessage")

    // ═══════════════════════════════════════════════════════════════════
    // Video Errors
    // ═══════════════════════════════════════════════════════════════════
    
    data object VideoNotFound : AppException("Video not found")
    
    data object UnsupportedFormat : AppException("Video format not supported")
    
    data object GeoRestricted : AppException("This video is not available in your region")
    
    data object VideoPrivate : AppException("This video is private")
    
    data object VideoDeleted : AppException("This video has been deleted")

    // ═══════════════════════════════════════════════════════════════════
    // Download Errors
    // ═══════════════════════════════════════════════════════════════════
    
    data class DownloadFailed(val reason: String) : 
        AppException("Download failed: $reason")
    
    data object InsufficientStorage : 
        AppException("Not enough storage space")
    
    data object DownloadCancelled : 
        AppException("Download was cancelled")
    
    data object FileCorrupted : 
        AppException("Downloaded file is corrupted")

    // ═══════════════════════════════════════════════════════════════════
    // Storage Errors
    // ═══════════════════════════════════════════════════════════════════
    
    data object StoragePermissionDenied : 
        AppException("Storage permission required")
    
    data object StorageUnavailable : 
        AppException("Storage is not available")
    
    data class FileNotFound(val fileName: String) : 
        AppException("File not found: $fileName")

    // ═══════════════════════════════════════════════════════════════════
    // Parsing Errors
    // ═══════════════════════════════════════════════════════════════════
    
    data class ParsingError(val details: String) : 
        AppException("Failed to parse data: $details")
    
    data object InvalidUrl : 
        AppException("Invalid URL format")

    // ═══════════════════════════════════════════════════════════════════
    // Unknown Errors
    // ═══════════════════════════════════════════════════════════════════
    
    data class Unknown(val details: String) : 
        AppException("An unexpected error occurred: $details")

    /**
     * Returns a user-friendly message for display.
     */
    fun toUserMessage(): String = when (this) {
        is NoInternet -> "Please check your internet connection and try again."
        is ServerError -> "Our servers are busy. Please try again in a moment."
        is Timeout -> "The request took too long. Please try again."
        is HttpError -> "Something went wrong. Please try again."
        
        is VideoNotFound -> "We couldn't find this video."
        is UnsupportedFormat -> "This video format is not supported."
        is GeoRestricted -> "This video is not available in your region."
        is VideoPrivate -> "This video is private."
        is VideoDeleted -> "This video is no longer available."
        
        is DownloadFailed -> "Download failed. Please try again."
        is InsufficientStorage -> "Not enough storage. Free up some space and try again."
        is DownloadCancelled -> "Download was cancelled."
        is FileCorrupted -> "Downloaded file is corrupted. Please try again."
        
        is StoragePermissionDenied -> "Storage permission is required to save videos."
        is StorageUnavailable -> "Storage is not available."
        is FileNotFound -> "The file could not be found."
        
        is ParsingError -> "Failed to process the video."
        is InvalidUrl -> "Please enter a valid URL."
        
        is Unknown -> "Something went wrong. Please try again."
    }

    /**
     * Returns true if this error is recoverable (can retry).
     */
    fun isRetryable(): Boolean = when (this) {
        is NoInternet, is ServerError, is Timeout, is DownloadFailed -> true
        else -> false
    }
}
