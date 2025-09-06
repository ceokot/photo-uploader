package xyz.okot.uploader.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.okot.uploader.data.UploadWorkers

class ImmediateUploadUseCase(
    private val workers: UploadWorkers,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    suspend operator fun invoke() = withContext(defaultDispatcher) {
        workers.triggerImmediateUpload()
    }
}