package xyz.okot.uploader

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkerFactory
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import timber.log.Timber
import xyz.okot.uploader.di.initKoin

class UploaderApp : Application(), Configuration.Provider, KoinComponent {

    private val koinProvidedWorkerFactory: WorkerFactory by inject()

    override val workManagerConfiguration: Configuration by lazy {
        Configuration.Builder()
            .setWorkerFactory(koinProvidedWorkerFactory)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        initKoin {
            androidLogger()
            androidContext(this@UploaderApp)
        }
    }
}
