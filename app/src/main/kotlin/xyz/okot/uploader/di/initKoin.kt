package xyz.okot.uploader.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import xyz.okot.uploader.browse.di.browseModule
import xyz.okot.uploader.data.di.dataModule
import xyz.okot.uploader.domain.di.domainModule

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            dataModule,
            domainModule,
            browseModule
        )
    }
}