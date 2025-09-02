package xyz.okot.uploader.domain.usecase

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import xyz.okot.uploader.data.local.Upload
import xyz.okot.uploader.data.UploadRepository

class GetAllUploadsUseCaseTest {
    private val uploadRepository: UploadRepository = mockk(relaxed = true)
    private val getAllUploadsUseCase = GetAllUploadsUseCase(uploadRepository)

    @Test
    fun shouldReturnAllUploads() = runTest {
        // Given
        val upload = Upload("id")
        every { uploadRepository.getAllUploads() } returns flowOf(listOf(upload))
        // When
        val result = getAllUploadsUseCase()
        // Then
        result.collect { uploads ->
            assert(uploads.size == 1)
            assert(uploads[0].id == upload.id)
        }
    }

}