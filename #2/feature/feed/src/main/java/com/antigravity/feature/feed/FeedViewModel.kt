package com.antigravity.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoCategory
import com.antigravity.domain.repository.UserRepository
import com.antigravity.domain.usecase.GetRecommendationsUseCase
import com.antigravity.domain.usecase.GetTrendingVideosUseCase
import com.antigravity.domain.usecase.GetVideosByCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for the Feed Screen.
 */
data class FeedUiState(
    val isLoading: Boolean = true,
    val selectedCategory: VideoCategory? = null,
    val continueWatching: List<Video> = emptyList(),
    val error: String? = null
)

/**
 * Actions that can be performed on the Feed Screen.
 */
sealed interface FeedAction {
    data object Refresh : FeedAction
    data class SelectCategory(val category: VideoCategory?) : FeedAction
    data class ToggleFavorite(val video: Video) : FeedAction
    data object DismissError : FeedAction
}

/**
 * ViewModel for the Feed Screen.
 */
@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getTrendingVideosUseCase: GetTrendingVideosUseCase,
    private val getVideosByCategoryUseCase: GetVideosByCategoryUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    // Selected category state for video filtering
    private val selectedCategoryFlow = MutableStateFlow<VideoCategory?>(null)

    // Trending videos (main feed)
    val trendingVideos: Flow<PagingData<Video>> = getTrendingVideosUseCase()
        .cachedIn(viewModelScope)

    // Recommendations (personalized)
    val recommendations: Flow<PagingData<Video>> = getRecommendationsUseCase()
        .cachedIn(viewModelScope)

    // Category-filtered videos
    @OptIn(ExperimentalCoroutinesApi::class)
    val categoryVideos: Flow<PagingData<Video>> = selectedCategoryFlow
        .flatMapLatest { category ->
            if (category != null) {
                getVideosByCategoryUseCase(category)
            } else {
                getTrendingVideosUseCase()
            }
        }
        .cachedIn(viewModelScope)

    // Continue watching
    val continueWatching: StateFlow<List<Video>> = userRepository.getContinueWatching()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Available categories
    val categories = listOf(
        null, // "All" option
        VideoCategory.TRENDING,
        VideoCategory.MUSIC,
        VideoCategory.ENTERTAINMENT,
        VideoCategory.EDUCATION,
        VideoCategory.GAMING,
        VideoCategory.SPORTS,
        VideoCategory.NATURE,
        VideoCategory.TECHNOLOGY
    )

    init {
        loadInitialData()
    }

    /**
     * Handle user actions.
     */
    fun onAction(action: FeedAction) {
        when (action) {
            is FeedAction.Refresh -> refresh()
            is FeedAction.SelectCategory -> selectCategory(action.category)
            is FeedAction.ToggleFavorite -> toggleFavorite(action.video)
            is FeedAction.DismissError -> dismissError()
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Update streak on app open
            userRepository.updateDailyStreak()
            
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // Trigger refresh by invalidating paging sources
            // This will be handled by the paging library
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun selectCategory(category: VideoCategory?) {
        selectedCategoryFlow.value = category
        _uiState.update { it.copy(selectedCategory = category) }
    }

    private fun toggleFavorite(video: Video) {
        viewModelScope.launch {
            userRepository.toggleFavorite(video)
        }
    }

    private fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
