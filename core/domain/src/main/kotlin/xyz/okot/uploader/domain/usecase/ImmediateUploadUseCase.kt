package xyz.okot.uploader.domain.usecase

import xyz.okot.uploader.data.UploadWorkers

class ImmediateUploadUseCase(
    private val workers: UploadWorkers
) {
    operator fun invoke() {
        workers.triggerImmediateUpload()
    }
}