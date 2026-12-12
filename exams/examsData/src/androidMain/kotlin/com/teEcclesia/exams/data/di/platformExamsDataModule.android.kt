package com.teEcclesia.exams.data.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.teEcclesia.exams.data.dataSource.local.AndroidExamLocalFileStorage
import com.teEcclesia.exams.data.dataSource.local.ExamLocalFileStorage
import com.teEcclesia.exams.data.dataSource.local.db.EXAMS_MIGRATION_1_2
import com.teEcclesia.exams.data.dataSource.local.db.ExamsDatabase
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformExamsDataModule: Module = module {
    single<ExamLocalFileStorage> { AndroidExamLocalFileStorage(get()) }
    single<ExamsDatabase> {
        val context = get<Context>()
        val dbFile = context.getDatabasePath(ExamsDatabase.DATABASE_NAME)
        Room.databaseBuilder<ExamsDatabase>(
            context = context.applicationContext,
            name = dbFile.absolutePath
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .addMigrations(EXAMS_MIGRATION_1_2)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}
