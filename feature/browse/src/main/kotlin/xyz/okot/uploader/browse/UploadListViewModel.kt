package xyz.okot.uploader.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import xyz.okot.uploader.domain.model.UploadStatus
import xyz.okot.uploader.domain.usecase.DeleteUploadUseCase
import xyz.okot.uploader.domain.usecase.GetAllUploadsUseCase
import xyz.okot.uploader.domain.usecase.QueueUploadsUseCase

class UploadListViewModel(
    private val getAllUploadsUseCase: GetAllUploadsUseCase,
    private val queueUploadsUseCase: QueueUploadsUseCase,
    private val deleteUploadUseCase: DeleteUploadUseCase
) : ViewModel() {

    private var observeUploadsJob: Job? = null

    private val _state = MutableStateFlow(UploadListState())
    val state = _state
        .onStart {
            observeUploads()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _state.value
        )

    fun onAction(action: UploadListAction) {
        when (action) {
            is UploadListAction.OnUploadSelected -> viewModelScope.launch {
                queueUploadsUseCase(action.uris)
            }

            is UploadListAction.OnUploadDelete -> viewModelScope.launch {
                deleteUploadUseCase(action.upload)
            }

            is UploadListAction.OnTabSelected -> {
                _state.update {
                    it.copy(selectedTabIndex = action.index)
                }
            }
            else -> Unit
        }
    }

    private fun observeUploads() = viewModelScope.launch {
        observeUploadsJob?.cancel()
        observeUploadsJob = getAllUploadsUseCase()
            .onEach { uploads ->
                _state.update { state ->
                    state.copy(
                        pendingUploads = uploads.filter { it.status != UploadStatus.Success },
                        completedUploads = uploads.filter { it.status == UploadStatus.Success }
                    )
                }
            }
            .launchIn(viewModelScope)
    }

}