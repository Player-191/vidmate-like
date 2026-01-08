package com.antigravity.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.core.common.result.Result
import com.antigravity.domain.model.DownloadQueue
import com.antigravity.domain.model.DownloadStatus
import com.antigravity.domain.model.DownloadTask
import com.antigravity.domain.usecase.CancelDownloadUseCase
import com.antigravity.domain.usecase.ObserveDownloadQueueUseCase
import com.antigravity.domain.usecase.PauseDownloadUseCase
import com.antigravity.domain.usecase.ResumeDownloadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for Downloads Screen.
 */
data class DownloadsUiState(
    val selectedTab: DownloadTab = DownloadTab.ACTIVE,
    val showDeleteDialog: Boolean = false,
    val taskToDelete: DownloadTask? = null,
    val error: String? = null
)

/**
 * Download tabs for filtering.
 */
enum class DownloadTab(val label: String) {
    ACTIVE("Active"),
    COMPLETED("Completed"),
    FAILED("Failed")
}

/**
 * Actions for Downloads Screen.
 */
sealed interface DownloadsAction {
    data class SelectTab(val tab: DownloadTab) : DownloadsAction
    data class PauseDownload(val taskId: String) : DownloadsAction
    data class ResumeDownload(val taskId: String) : DownloadsAction
    data class CancelDownload(val taskId: String) : DownloadsAction
    data class ShowDeleteDialog(val task: DownloadTask) : DownloadsAction
    data object HideDeleteDialog : DownloadsAction
    data object ConfirmDelete : DownloadsAction
    data object DismissError : DownloadsAction
}

/**
 * ViewModel for Downloads Screen.
 */
@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val observeDownloadQueueUseCase: ObserveDownloadQueueUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val cancelDownloadUseCase: CancelDownloadUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DownloadsUiState())
    val uiState: StateFlow<DownloadsUiState> = _uiState.asStateFlow()

    val downloadQueue: StateFlow<DownloadQueue> = observeDownloadQueueUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DownloadQueue()
        )

    /**
     * Handle user actions.
     */
    fun onAction(action: DownloadsAction) {
        when (action) {
            is DownloadsAction.SelectTab -> selectTab(action.tab)
            is DownloadsAction.PauseDownload -> pauseDownload(action.taskId)
            is DownloadsAction.ResumeDownload -> resumeDownload(action.taskId)
            is DownloadsAction.CancelDownload -> showDeleteDialog(action.taskId)
            is DownloadsAction.ShowDeleteDialog -> showDeleteDialog(action.task)
            is DownloadsAction.HideDeleteDialog -> hideDeleteDialog()
            is DownloadsAction.ConfirmDelete -> confirmDelete()
            is DownloadsAction.DismissError -> dismissError()
        }
    }

    private fun selectTab(tab: DownloadTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    private fun pauseDownload(taskId: String) {
        viewModelScope.launch {
            when (val result = pauseDownloadUseCase(taskId)) {
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.exception.toUserMessage()) }
                }
                else -> { /* Success or Loading */ }
            }
        }
    }

    private fun resumeDownload(taskId: String) {
        viewModelScope.launch {
            when (val result = resumeDownloadUseCase(taskId)) {
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.exception.toUserMessage()) }
                }
                else -> { /* Success or Loading */ }
            }
        }
    }

    private fun showDeleteDialog(taskId: String) {
        val task = downloadQueue.value.let { queue ->
            queue.activeDownloads.find { it.id == taskId }
                ?: queue.queuedDownloads.find { it.id == taskId }
                ?: queue.completedDownloads.find { it.id == taskId }
                ?: queue.failedDownloads.find { it.id == taskId }
        }
        task?.let { showDeleteDialog(it) }
    }

    private fun showDeleteDialog(task: DownloadTask) {
        _uiState.update { 
            it.copy(
                showDeleteDialog = true, 
                taskToDelete = task
            ) 
        }
    }

    private fun hideDeleteDialog() {
        _uiState.update { 
            it.copy(
                showDeleteDialog = false, 
                taskToDelete = null
            ) 
        }
    }

    private fun confirmDelete() {
        val task = uiState.value.taskToDelete ?: return
        viewModelScope.launch {
            when (val result = cancelDownloadUseCase(task.id)) {
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.exception.toUserMessage()) }
                }
                else -> { /* Success or Loading */ }
            }
            hideDeleteDialog()
        }
    }

    private fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
