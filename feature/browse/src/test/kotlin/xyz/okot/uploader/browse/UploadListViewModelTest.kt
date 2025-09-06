package xyz.okot.uploader.browse

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import xyz.okot.uploader.domain.model.UploadModel
import xyz.okot.uploader.domain.model.UploadStatus
import xyz.okot.uploader.domain.usecase.DeleteUploadUseCase
import xyz.okot.uploader.domain.usecase.GetAllUploadsUseCase
import xyz.okot.uploader.domain.usecase.QueueUploadsUseCase
import xyz.okot.uploader.testing.MainDispatcherRule

class UploadListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getAllUploadsUseCase = mockk<GetAllUploadsUseCase>(relaxed = true)
    private val queueUploadsUseCase = mockk<QueueUploadsUseCase>(relaxed = true)
    private val deleteUploadUseCase = mockk<DeleteUploadUseCase>(relaxed = true)

    private lateinit var viewModel: UploadListViewModel

    @Before
    fun setup() {
        val queued = UploadModel("queued", status = UploadStatus.Queued)
        val completed = UploadModel("completed", status = UploadStatus.Success)
        coEvery { getAllUploadsUseCase() } returns flowOf(listOf(queued, completed))

        viewModel = createViewModel()
    }

    private fun createViewModel() =  UploadListViewModel(
        getAllUploadsUseCase,
        queueUploadsUseCase,
        deleteUploadUseCase
    )

    @Test
    fun shouldRefreshUploads() = runTest {
        // Given
        viewModel = createViewModel()
        // When
        viewModel.state.test {
            val emission = awaitItem()
            // Then
            assertTrue(emission.pendingUploads[0].id == "queued")
            assertTrue(emission.completedUploads[0].id == "completed")
        }
    }

    @Test
    fun shouldSetSelectedTabIndex() = runTest {
        // Given
        val action = UploadListAction.OnTabSelected(1)
        // When
        viewModel.onAction(action)
        // Then
        viewModel.state.test {
            val emission = awaitItem()
            assertEquals(1, emission.selectedTabIndex)
        }
    }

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