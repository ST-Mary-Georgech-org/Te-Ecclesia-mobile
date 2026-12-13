package com.teEcclesia.materials.data.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.teEcclesia.materials.data.dataSource.local.db.MaterialsDatabase
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformMaterialsDataModule: Module = module {
    single<MaterialsDatabase> {
        val context = get<Context>()
        val dbFile = context.getDatabasePath(MaterialsDatabase.DATABASE_NAME)
        Room.databaseBuilder<MaterialsDatabase>(
            context = context.applicationContext,
            name = dbFile.absolutePath
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}
