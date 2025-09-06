package xyz.okot.uploader.data.remote

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import xyz.okot.uploader.data.local.UploadDao

class UploadWorkerFactory(
    private val uploadDao: UploadDao,
    private val storage: FirebaseStorage,
    private val firebaseAuth: FirebaseAuth
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        return UploadWorker(appContext, workerParameters, uploadDao, storage, firebaseAuth)
    }
}