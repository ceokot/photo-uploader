package xyz.okot.uploader.di

import androidx.room.Room
import org.koin.dsl.module
import xyz.okot.uploader.data.local.AppDatabase

val testModule = module {
    factory<AppDatabase> {
        Room.inMemoryDatabaseBuilder(get(), AppDatabase::class.java).build()
    }
}