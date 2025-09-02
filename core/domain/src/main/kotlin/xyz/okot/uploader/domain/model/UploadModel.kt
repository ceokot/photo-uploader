package xyz.okot.uploader.domain.model

import xyz.okot.uploader.data.local.UploadStatus as DataUploadStatus
import java.util.Date

data class UploadModel(
    val id: String = "",
    val uri: String = "",
    val status: UploadStatus = UploadStatus.Queued,
    val progress: Int = 0,
    val url: String? = null,
    val createdAt: Date = Date(),
    val uploadedAt: Date? = null,
)

enum class UploadStatus {
    Queued,
    Uploading,
    Success,
    Failed
}

fun DataUploadStatus.toModel() = when (this) {
    DataUploadStatus.QUEUED -> UploadStatus.Queued
    DataUploadStatus.UPLOADING -> UploadStatus.Uploading
    DataUploadStatus.SUCCESS -> UploadStatus.Success
    DataUploadStatus.FAILED -> UploadStatus.Failed
}
