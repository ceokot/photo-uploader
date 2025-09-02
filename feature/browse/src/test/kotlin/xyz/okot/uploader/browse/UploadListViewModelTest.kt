package xyz.okot.uploader.browse

import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Test
import xyz.okot.uploader.domain.model.UploadModel
import xyz.okot.uploader.domain.usecase.DeleteUploadUseCase
import xyz.okot.uploader.domain.usecase.GetAllUploadsUseCase
import xyz.okot.uploader.domain.usecase.QueueUploadsUseCase

class UploadListViewModelTest {
    private val getAllUploadsUseCase = mockk<GetAllUploadsUseCase>()
    private val queueUploadsUseCase = mockk<QueueUploadsUseCase>()
    private val deleteUploadUseCase = mockk<DeleteUploadUseCase>()

    private val viewModel = UploadListViewModel(
        getAllUploadsUseCase,
        queueUploadsUseCase,
        deleteUploadUseCase
    )

    @Test
    fun shouldQueueUploads() {
        // Given
        val action = UploadListAction.OnUploadSelected(listOf("uri1", "uri2"))
        // When
        viewModel.onAction(action)
        // Then
        coVerify { queueUploadsUseCase(action.uris) }
    }

    @Test
    fun shouldDeleteUpload() {
        // Given
        val action = UploadListAction.OnUploadDelete(UploadModel())
        // When
        viewModel.onAction(action)
        // Then
        coVerify { deleteUploadUseCase(action.upload) }
    }
}