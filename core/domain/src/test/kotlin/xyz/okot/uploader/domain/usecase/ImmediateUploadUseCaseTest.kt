package xyz.okot.uploader.domain.usecase

import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import xyz.okot.uploader.data.UploadWorkers

class ImmediateUploadUseCaseTest {
    private val workers: UploadWorkers = mockk(relaxed = true)
    private val immediateUploadUseCase = ImmediateUploadUseCase(workers)

    @Test
    fun shouldTriggerImmediateUpload() {
        // When
        immediateUploadUseCase()
        // Then
        verify { workers.triggerImmediateUpload() }
    }

}