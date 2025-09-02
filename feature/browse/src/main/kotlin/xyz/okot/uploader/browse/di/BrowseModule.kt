package xyz.okot.uploader.browse.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import xyz.okot.uploader.browse.UploadListViewModel

val browseModule = module {
    viewModelOf(::UploadListViewModel)
}
