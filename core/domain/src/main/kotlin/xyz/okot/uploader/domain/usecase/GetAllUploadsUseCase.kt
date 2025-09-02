package xyz.okot.uploader.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import xyz.okot.uploader.data.UploadRepository
import xyz.okot.uploader.domain.model.UploadModel
import xyz.okot.uploader.domain.model.toModel
import java.util.Date

class GetAllUploadsUseCase(
    private val uploadRepository: UploadRepository
) {
    operator fun invoke(): Flow<List<UploadModel>> {
        return uploadRepository.getAllUploads().map { uploads ->
            uploads.map { upload ->
                UploadModel(
                    id = upload.id,
                    uri = upload.uri,
                    url = upload.downloadUrl,
                    status = upload.status.toModel(),
                    progress = upload.progress,
                    createdAt = Date(upload.createdAt),
                    uploadedAt = upload.uploadedAt?.let { Date(it) },
                )
            }
        }
    }
}