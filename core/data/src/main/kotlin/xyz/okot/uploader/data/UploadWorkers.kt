package xyz.okot.uploader.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import timber.log.Timber
import xyz.okot.uploader.data.remote.UploadWorker
import java.util.concurrent.TimeUnit

class UploadWorkers(private val context: Context) {

    init {
        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        firebaseAppCheck.installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance()
        )
        setupUploadWorker(context)
    }

    private fun setupUploadWorker(context: Context) {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val periodicUploadWorkRequest =
                PeriodicWorkRequestBuilder<UploadWorker>(1, TimeUnit.MINUTES)
                    .setConstraints(constraints)
                    .build()

            WorkManager.Companion.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_UPLOAD_WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE,
                periodicUploadWorkRequest
            )
        } catch (e: Exception) {
            Timber.Forest.e(e, "setupUploadWorker: FAILED")
        }
    }

    fun triggerImmediateUpload() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val oneTimeUploadWorkRequest = OneTimeWorkRequestBuilder<UploadWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.Companion.getInstance(context).enqueueUniqueWork(
                IMMEDIATE_UPLOAD_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                oneTimeUploadWorkRequest
            )
        } catch (e: Exception) {
            Timber.Forest.e(e, "triggerImmediateUpload: FAILED")
        }
    }

    companion object {
        private const val PERIODIC_UPLOAD_WORK_NAME = "PeriodicUploadWorker"
        private const val IMMEDIATE_UPLOAD_WORK_NAME = "ImmediateUploadWorker"
    }
}