package xyz.okot.uploader.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.okot.uploader.data.UploadRepository
import xyz.okot.uploader.domain.model.UploadModel

class DeleteUploadUseCase(
    private val uploadRepository: UploadRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(upload: UploadModel) = withContext(ioDispatcher) {
        uploadRepository.delete(upload.id)
    }
}