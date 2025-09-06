package xyz.okot.uploader.data.di

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import xyz.okot.uploader.data.local.AppDatabase
import xyz.okot.uploader.data.DefaultUploadRepository
import xyz.okot.uploader.data.local.UploadDao
import xyz.okot.uploader.data.UploadRepository
import xyz.okot.uploader.data.remote.UploadWorker
import xyz.okot.uploader.data.UploadWorkers
import kotlin.getValue


val dataModule = module {
    single {
        AppDatabase.getDatabase(get())
    }
    single { get<AppDatabase>().uploadDao() }
    single { DefaultUploadRepository(get()) }.bind<UploadRepository>()

    single { FirebaseStorage.getInstance() }
    single { FirebaseAuth.getInstance() }
    single { UploadWorkers(get()) }
    singleOf(::KoinWorkerFactory).bind<WorkerFactory>()
}

class KoinWorkerFactory : WorkerFactory(), KoinComponent {
    private val uploadDao: UploadDao by inject()
    private val firebaseStorage: FirebaseStorage by inject()
    private val firebaseAuth: FirebaseAuth by inject()

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        return when (workerClassName) {
            UploadWorker::class.java.name ->
                UploadWorker(appContext, workerParameters, uploadDao, firebaseStorage, firebaseAuth) // Pass FirebaseAuth
            else -> null
        }
    }
}