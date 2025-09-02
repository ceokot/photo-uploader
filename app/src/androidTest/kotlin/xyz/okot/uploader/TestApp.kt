package xyz.okot.uploader

import android.app.Application
import androidx.test.platform.app.InstrumentationRegistry
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import xyz.okot.uploader.browse.di.browseModule
import xyz.okot.uploader.data.di.dataModule
import xyz.okot.uploader.di.testModule
import xyz.okot.uploader.domain.di.domainModule

class TestApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(InstrumentationRegistry.getInstrumentation().targetContext)
            modules(
                dataModule,
                domainModule,
                browseModule,
                testModule
            )
        }
    }
}