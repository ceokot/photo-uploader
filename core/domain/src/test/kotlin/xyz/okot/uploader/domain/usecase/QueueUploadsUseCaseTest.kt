package xyz.okot.uploader.domain.usecase

import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import xyz.okot.uploader.data.UploadRepository
import xyz.okot.uploader.data.local.UploadStatus

class QueueUploadsUseCaseTest {
    private val uploadRepository: UploadRepository = mockk(relaxed = true)
    private val immediateUploadUseCase: ImmediateUploadUseCase = mockk(relaxed = true)
    private val queueUploadsUseCase = QueueUploadsUseCase(uploadRepository, immediateUploadUseCase)

    @Test
    fun shouldQueueUploadsAndTriggerImmediateUpload() = runTest {
        // Given
        val uris = listOf("uri1", "uri2", "uri3")
        // When
        queueUploadsUseCase(uris)
        // Then
        coVerify {
            uploadRepository.addUploads(match {
                it.size == uris.size && it.all { upload -> uris.contains(upload.uri) && upload.status == UploadStatus.QUEUED }
            })
            immediateUploadUseCase.invoke()
        }
    }

}