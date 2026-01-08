package com.antigravity.feature.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoAnalysisResult
import com.antigravity.domain.model.VideoFormat
import com.antigravity.domain.repository.UserRepository
import com.antigravity.domain.repository.VideoRepository
import com.antigravity.domain.usecase.AnalyzeVideoUseCase
import com.antigravity.domain.usecase.StartDownloadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for the Player Screen.
 */
data class PlayerUiState(
    val isLoading: Boolean = true,
    val video: Video? = null,
    val analysisResult: VideoAnalysisResult? = null,
    val selectedFormat: VideoFormat? = null,
    val relatedVideos: List<Video> = emptyList(),
    val isFavorite: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val showFormatSheet: Boolean = false,
    val error: String? = null
)

/**
 * Actions for the Player Screen.
 */
sealed interface PlayerAction {
    data object ToggleFavorite : PlayerAction
    data class SelectFormat(val format: VideoFormat) : PlayerAction
    data object StartDownload : PlayerAction
    data object ShowFormatSheet : PlayerAction
    data object HideFormatSheet : PlayerAction
    data class UpdateWatchProgress(val progress: Float) : PlayerAction
    data object DismissError : PlayerAction
}

/**
 * ViewModel for the Player Screen.
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val videoRepository: VideoRepository,
    private val userRepository: UserRepository,
    private val analyzeVideoUseCase: AnalyzeVideoUseCase,
    private val startDownloadUseCase: StartDownloadUseCase
) : ViewModel() {

    private val videoId: String = savedStateHandle.get<String>("videoId") ?: ""

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        loadVideo()
    }

    /**
     * Handle user actions.
     */
    fun onAction(action: PlayerAction) {
        when (action) {
            is PlayerAction.ToggleFavorite -> toggleFavorite()
            is PlayerAction.SelectFormat -> selectFormat(action.format)
            is PlayerAction.StartDownload -> startDownload()
            is PlayerAction.ShowFormatSheet -> showFormatSheet()
            is PlayerAction.HideFormatSheet -> hideFormatSheet()
            is PlayerAction.UpdateWatchProgress -> updateWatchProgress(action.progress)
            is PlayerAction.DismissError -> dismissError()
        }
    }

    private fun loadVideo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Load video details
            when (val result = videoRepository.getVideoById(videoId)) {
                is Result.Success -> {
                    val video = result.data
                    val isFavorite = userRepository.isFavorite(videoId)
                    
                    _uiState.update { 
                        it.copy(
                            video = video,
                            isFavorite = isFavorite,
                            isLoading = false
                        )
                    }

                    // Load analysis and related videos
                    loadAnalysis(video)
                    loadRelatedVideos()
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            error = result.exception.toUserMessage(),
                            isLoading = false
                        )
                    }
                }
                is Result.Loading -> { /* Already loading */ }
            }
        }
    }

    private fun loadAnalysis(video: Video) {
        viewModelScope.launch {
            // For direct videos, use the video URL for analysis
            val url = video.previewUrl ?: return@launch

            when (val result = analyzeVideoUseCase(url)) {
                is Result.Success -> {
                    val analysis = result.data
                    _uiState.update {
                        it.copy(
                            analysisResult = analysis,
                            selectedFormat = analysis.recommendedFormat
                        )
                    }
                }
                is Result.Error -> {
                    // Non-fatal, just log
                }
                is Result.Loading -> { /* Loading */ }
            }
        }
    }

    private fun loadRelatedVideos() {
        viewModelScope.launch {
            when (val result = videoRepository.getRelatedVideos(videoId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(relatedVideos = result.data) }
                }
                is Result.Error -> { /* Non-fatal */ }
                is Result.Loading -> { /* Loading */ }
            }
        }
    }

    private fun toggleFavorite() {
        viewModelScope.launch {
            uiState.value.video?.let { video ->
                userRepository.toggleFavorite(video)
                _uiState.update { it.copy(isFavorite = !it.isFavorite) }
            }
        }
    }

    private fun selectFormat(format: VideoFormat) {
        _uiState.update { it.copy(selectedFormat = format) }
    }

    private fun showFormatSheet() {
        _uiState.update { it.copy(showFormatSheet = true) }
    }

    private fun hideFormatSheet() {
        _uiState.update { it.copy(showFormatSheet = false) }
    }

    private fun startDownload() {
        viewModelScope.launch {
            val video = uiState.value.video ?: return@launch
            val format = uiState.value.selectedFormat ?: return@launch

            _uiState.update { it.copy(isDownloading = true, showFormatSheet = false) }

            when (val result = startDownloadUseCase(video, format)) {
                is Result.Success -> {
                    _uiState.update { 
                        it.copy(
                            isDownloading = false,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            error = result.exception.toUserMessage()
                        )
                    }
                }
                is Result.Loading -> { /* Loading */ }
            }
        }
    }

    private fun updateWatchProgress(progress: Float) {
        viewModelScope.launch {
            uiState.value.video?.let { video ->
                userRepository.addToHistory(video, progress)
                userRepository.addWatchTime((progress * video.duration).toLong())
            }
        }
    }

    private fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
