package xyz.okot.uploader.data

import app.cash.turbine.test
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import xyz.okot.uploader.data.local.Upload
import xyz.okot.uploader.data.local.UploadDao

class UploadRepositoryTest {
    private val uploadDao = mockk<UploadDao>(relaxed = true)

    private val uploadRepository: UploadRepository = DefaultUploadRepository(uploadDao)

    @Test
    fun shouldGetAllUploads() = runTest {
        // Given
        val upload = Upload(id = "id")
        every { uploadDao.getAllUploads() } returns flowOf(listOf(upload))
        // When
        uploadRepository.getAllUploads().test {
            val uploads = awaitItem()
            // Then
            assertEquals(1, uploads.size)
            assertEquals("id", uploads[0].id)
            awaitComplete()
        }
    }

    @Test
    fun shouldAddUploads() = runTest {
        // Given
        val uploads = listOf<Upload>()
        // When
        uploadRepository.addUploads(uploads)
        // Then
        coVerify { uploadDao.insert(*uploads.toTypedArray()) }
    }

    @Test
    fun shouldDeleteUpload() {
        // Given
        val uploadId = "uploadId"
        // When
        runTest {
            uploadRepository.delete(uploadId)
        }
        // Then
        coVerify { uploadDao.deleteById(uploadId) }
    }

}