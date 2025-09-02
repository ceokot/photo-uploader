package xyz.okot.uploader.browse

import xyz.okot.uploader.domain.model.UploadModel

data class UploadListState(
    val selection: List<String> = emptyList(),
    val pendingUploads: List<UploadModel> = emptyList(),
    val completedUploads: List<UploadModel> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTabIndex: Int = 0
)