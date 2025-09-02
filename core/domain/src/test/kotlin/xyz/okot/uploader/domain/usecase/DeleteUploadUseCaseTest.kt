package xyz.okot.uploader.domain.usecase

import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import xyz.okot.uploader.data.UploadRepository
import xyz.okot.uploader.domain.model.UploadModel

class DeleteUploadUseCaseTest {

    private val uploadRepository: UploadRepository = mockk(relaxed = true)
    private val deleteUploadUseCase = DeleteUploadUseCase(uploadRepository)

    @Test
    fun shouldDeleteUpload() = runTest {
        // Given
        val upload = UploadModel("id")
        // When
        deleteUploadUseCase(upload)
        // Then
        coVerify { uploadRepository.delete(upload.id) }
    }

}