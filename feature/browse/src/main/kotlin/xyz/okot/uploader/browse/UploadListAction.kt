package xyz.okot.uploader.browse

import xyz.okot.uploader.domain.model.UploadModel

sealed interface UploadListAction {
    data class OnUploadSelected(val uris: List<String>): UploadListAction
    data class OnUploadDelete(val upload: UploadModel): UploadListAction
    data class OnUploadClick(val upload: UploadModel): UploadListAction
    data class OnTabSelected(val index: Int): UploadListAction
}