package xyz.okot.uploader.domain.di

import org.koin.dsl.module
import xyz.okot.uploader.domain.usecase.DeleteUploadUseCase
import xyz.okot.uploader.domain.usecase.GetAllUploadsUseCase
import xyz.okot.uploader.domain.usecase.ImmediateUploadUseCase
import xyz.okot.uploader.domain.usecase.QueueUploadsUseCase


val domainModule = module {
    factory { DeleteUploadUseCase(get()) }
    factory { GetAllUploadsUseCase(get()) }
    factory { ImmediateUploadUseCase(get()) }
    factory { QueueUploadsUseCase(get(), get()) }
}
