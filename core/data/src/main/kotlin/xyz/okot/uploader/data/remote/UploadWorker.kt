package xyz.okot.uploader.data.remote

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import xyz.okot.uploader.data.local.UploadDao
import xyz.okot.uploader.data.local.UploadStatus
import java.util.concurrent.atomic.AtomicBoolean

class UploadWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val uploadDao: UploadDao,
    private val storage: FirebaseStorage,
    private val firebaseAuth: FirebaseAuth
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        try {
            var currentUser = firebaseAuth.currentUser
            if (currentUser == null) {
                Timber.d("No current user, attempting anonymous sign-in.")
                firebaseAuth.signInAnonymously().await()
                currentUser = firebaseAuth.currentUser
                if (currentUser != null) {
                    Timber.d("Anonymous sign-in successful. UID: ${currentUser.uid}")
                } else {
                    Timber.w("Anonymous sign-in failed.")
                }
            }

            val uid = currentUser?.uid
            if (uid == null) {
                Timber.e("User UID is null even after sign-in attempt. Failing worker.")
                return Result.failure(workDataOf(ERROR_MESSAGE_KEY to "User authentication failed"))
            }
            Timber.d("Current user UID: $uid")

            val uploads = uploadDao.getQueuedUploads()
            Timber.d("Found ${uploads.size} uploads in queue.")

            if (uploads.isEmpty()) {
                return Result.success() // No work to do
            }

            val anyUploadFailed = AtomicBoolean(false)

            coroutineScope { // Scope for concurrent uploads
                uploads.forEach { upload ->
                    launch { // Launch a new coroutine for each upload
                        var lastReportedDbProgress = 0
                        try {
                            Timber.d("Starting upload for ID: ${upload.id}, URI: ${upload.uri}")
                            uploadDao.updateUploadStatus(upload.id, UploadStatus.UPLOADING, 0)
                            lastReportedDbProgress = 0
                            setProgress(workDataOf(UPLOAD_ID_KEY to upload.id, PROGRESS_KEY to 0))

                            val fileUri = upload.uri.toUri()
                            val sessionUri = upload.sessionUri?.toUri()
                            Timber.d("File URI: $fileUri, Session URI: $sessionUri")

                            val storageRef = storage.reference.child("uploads/$uid/${upload.id}")
                            Timber.d("Storage reference: ${storageRef.path}")

                            uploadFileWithProgress(storageRef, fileUri, sessionUri).collect { progressUpdate ->
                                when (progressUpdate) {
                                    is UploadProgress.InProgress -> {
                                        setProgress(workDataOf(UPLOAD_ID_KEY to upload.id, PROGRESS_KEY to progressUpdate.percentage))
                                        if (progressUpdate.percentage >= lastReportedDbProgress + PROGRESS_DB_UPDATE_THRESHOLD || progressUpdate.percentage == 100) {
                                            uploadDao.updateUploadStatus(upload.id, UploadStatus.UPLOADING, progressUpdate.percentage, progressUpdate.sessionUri)
                                            lastReportedDbProgress = progressUpdate.percentage
                                        }
                                    }
                                    is UploadProgress.Completed -> {
                                        uploadDao.updateUploadStatus(
                                            id = upload.id,
                                            status = UploadStatus.SUCCESS,
                                            progress = 100,
                                            downloadUrl = progressUpdate.downloadUrl,
                                            uploadedAt = System.currentTimeMillis()
                                        )
                                        setProgress(workDataOf(UPLOAD_ID_KEY to upload.id, PROGRESS_KEY to 100))
                                        Timber.i("Upload successful for ID: ${upload.id}. Download URL: ${progressUpdate.downloadUrl}")
                                        lastReportedDbProgress = 100 // Ensure it's marked as 100%
                                    }
                                }
                            }
                        } catch (exception: StorageException) {
                            Timber.e(exception, "StorageException during upload for ID: ${upload.id}. Code: ${exception.errorCode}, Message: ${exception.message}")
                            val errorMessage = "Storage error: ${exception.message} (Code: ${exception.errorCode})"
                            if (exception.errorCode == StorageException.ERROR_NOT_AUTHORIZED) {
                                firebaseAuth.signOut()
                            }
                            uploadDao.updateUploadStatus(upload.id, UploadStatus.FAILED, lastReportedDbProgress, errorMessage = errorMessage)
                            setProgress(workDataOf(UPLOAD_ID_KEY to upload.id, ERROR_MESSAGE_KEY to errorMessage))
                            anyUploadFailed.set(true)
                        } catch (e: Exception) {
                            Timber.e(e, "Generic exception during upload for ID: ${upload.id}")
                            uploadDao.updateUploadStatus(upload.id, UploadStatus.FAILED, lastReportedDbProgress, errorMessage = e.message ?: "Unknown error")
                            setProgress(workDataOf(UPLOAD_ID_KEY to upload.id, ERROR_MESSAGE_KEY to (e.message ?: "Unknown error")))
                            anyUploadFailed.set(true)
                        }
                    }
                }
            } 

            return if (anyUploadFailed.get()) {
                Timber.w("One or more uploads failed, retrying worker.")
                Result.retry()
            } else {
                Timber.i("All uploads processed successfully.")
                Result.success()
            }

        } catch (authException: Exception) {
            Timber.e(authException, "Authentication failed in doWork before uploads could start")
            return Result.retry()
        } catch (e: Exception) {
            Timber.e(e, "Unexpected error in doWork")
            return Result.failure()
        }
    }

    private fun uploadFileWithProgress(
        storageRef: StorageReference,
        fileUri: Uri,
        sessionUri: Uri? = null
    ): Flow<UploadProgress> = callbackFlow {
        Timber.d("uploadFileWithProgress: Starting for ${storageRef.path} with URI $fileUri")
        val uploadTask = storageRef.putFile(fileUri, StorageMetadata(), sessionUri)

        uploadTask.addOnProgressListener { snapshot ->
            val percentage = (100.0 * snapshot.bytesTransferred / snapshot.totalByteCount).toInt()
            trySend(UploadProgress.InProgress(percentage, uploadTask.snapshot.uploadSessionUri.toString()))
        }.addOnFailureListener { exception ->
            Timber.e(exception, "uploadFileWithProgress: AddOnFailureListener for ${storageRef.path}")
            close(exception) // Close the flow with the exception
        }

        uploadTask.continueWithTask { task ->
            if (!task.isSuccessful) {
                task.exception?.let { 
                    Timber.e(it, "uploadFileWithProgress: Task not successful for ${storageRef.path}")
                    throw it 
                }
                val genericError = RuntimeException("Firebase upload task failed without a specific exception for ${storageRef.path}.")
                Timber.e(genericError)
                throw genericError 
            }
            Timber.d("uploadFileWithProgress: Task successful, getting download URL for ${storageRef.path}")
            storageRef.downloadUrl
        }.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val downloadUri = task.result
                Timber.d("uploadFileWithProgress: Download URL received for ${storageRef.path}: $downloadUri")
                trySend(UploadProgress.Completed(downloadUri.toString()))
                close() // Close the flow successfully
            } else {
                Timber.e(task.exception, "uploadFileWithProgress: AddOnCompleteListener failed for ${storageRef.path}")
                close(task.exception ?: RuntimeException("Firebase upload completion failed or was cancelled for ${storageRef.path}."))
            }
        }

        awaitClose { 
            Timber.d("uploadFileWithProgress: Flow closing for ${storageRef.path}. Task cancelled: ${uploadTask.isCanceled}, In progress: ${uploadTask.isInProgress}")
            if (uploadTask.isInProgress) {
                uploadTask.cancel()
                Timber.d("uploadFileWithProgress: Actively cancelled upload task for ${storageRef.path}")
            }
        }
    }

    companion object {
        const val UPLOAD_ID_KEY = "upload_id"
        const val PROGRESS_KEY = "progress"
        const val ERROR_MESSAGE_KEY = "error_message"
        private const val PROGRESS_DB_UPDATE_THRESHOLD = 5 // Update DB every 5% progress change
    }

}

sealed class UploadProgress {
    data class InProgress(val percentage: Int, val sessionUri: String) : UploadProgress()
    data class Completed(val downloadUrl: String) : UploadProgress()
}
