package com.teEcclesia.exams.data.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.teEcclesia.exams.data.dataSource.local.ExamLocalFileStorage
import com.teEcclesia.exams.data.dataSource.local.IosExamLocalFileStorage
import com.teEcclesia.exams.data.dataSource.local.db.EXAMS_MIGRATION_1_2
import com.teEcclesia.exams.data.dataSource.local.db.ExamsDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual val platformExamsDataModule: Module = module {
    single<ExamLocalFileStorage> { IosExamLocalFileStorage() }
    single<ExamsDatabase> {
        val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null
        )
        val dbPath = "${documentDirectory?.path.orEmpty()}/${ExamsDatabase.DATABASE_NAME}"
        Room.databaseBuilder<ExamsDatabase>(
            name = dbPath
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .addMigrations(EXAMS_MIGRATION_1_2)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}
