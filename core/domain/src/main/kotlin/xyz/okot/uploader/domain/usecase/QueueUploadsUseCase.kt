package xyz.okot.uploader.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.okot.uploader.data.local.Upload
import xyz.okot.uploader.data.UploadRepository
import xyz.okot.uploader.data.local.UploadStatus
import java.util.UUID

class QueueUploadsUseCase(
    private val uploadRepository: UploadRepository,
    private val immediateUploadUseCase: ImmediateUploadUseCase,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    suspend operator fun invoke(uris: List<String>) = withContext(defaultDispatcher) {
        val uploads = uris.map { uri ->
            Upload(
                id = UUID.randomUUID().toString(),
                uri = uri,
                status = UploadStatus.QUEUED
            )
        }
        uploadRepository.addUploads(uploads)
        immediateUploadUseCase.invoke()
    }
}