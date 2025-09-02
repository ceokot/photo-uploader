package xyz.okot.uploader.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uploads")
data class Upload(
    @PrimaryKey val id: String = "",
    val uri: String = "",
    val status: UploadStatus = UploadStatus.QUEUED,
    val createdAt: Long = System.currentTimeMillis(),
    val progress: Int = 0,
    val sessionUri: String? = null,
    val errorMessage: String? = null,
    val downloadUrl: String? = null,
    val uploadedAt: Long? = null,
)

enum class UploadStatus {
    QUEUED,
    UPLOADING,
    SUCCESS,
    FAILED
}
