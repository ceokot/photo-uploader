package xyz.okot.uploader.data.remote

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.storage.FirebaseStorage
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import xyz.okot.uploader.data.local.UploadDao

@RunWith(RobolectricTestRunner::class)
class UploadWorkerTest {

    private val uploadDao = mockk<UploadDao>(relaxed = true)
    private val storage = mockk<FirebaseStorage>(relaxed = true)
    private val firebaseAuth = mockk<FirebaseAuth>(relaxed = true)
    val authTask = mockk<Task<AuthResult>>(relaxed = true)

    private lateinit var worker: UploadWorker

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        coEvery { authTask.isComplete } returns true

        worker = TestListenableWorkerBuilder<UploadWorker>(context)
            .setWorkerFactory(UploadWorkerFactory(uploadDao, storage, firebaseAuth))
            .build()
    }

    @Test
    fun shouldSignInAnonymously() = runTest {
        // Given
        every { firebaseAuth.currentUser } returns null
        every { authTask.result } returns mockk()
        every { firebaseAuth.signInAnonymously() } returns authTask
        // When
        worker.doWork()
        // Then
        verify { firebaseAuth.signInAnonymously() }
    }

    @Test
    fun shouldRetryWhenSignInAnonymouslyFails() = runTest {
        // Given
        every { firebaseAuth.currentUser } returns null
        val authResult = mockk<AuthResult>(relaxed = true)
        every { authResult.user } returns null
        every { authTask.result } returns authResult
        every { firebaseAuth.signInAnonymously() } returns authTask
        // When
        val result = worker.doWork()
        // Then
        verify { firebaseAuth.signInAnonymously() }
        assertEquals( Result.retry(), result)
    }

    @Test
    fun shouldReturnSuccessWhenNoPendingUploads() = runTest {
        // Given
        val firebaseUser = mockk<FirebaseUser>(relaxed = true)
        every { firebaseAuth.currentUser } returns firebaseUser
        coEvery { uploadDao.getQueuedUploads() } returns emptyList()
        // When
        val result = worker.doWork()
        // Then
        assertEquals(Result.success(), result)
    }
}