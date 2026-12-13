package com.teEcclesia.materials.data.di

import com.teEcclesia.designsystem.utils.offlineMediaStorageModule
import com.teEcclesia.materials.data.dataSource.local.MaterialsLocalDataSource
import com.teEcclesia.materials.data.dataSource.local.db.MaterialsDatabase
import com.teEcclesia.materials.data.repository.MaterialRepositoryImpl
import com.teEcclesia.materials.domain.repository.MaterialRepository
import org.koin.dsl.module

val materialsDataModule = module {
    includes(platformMaterialsDataModule, offlineMediaStorageModule)
    single { get<MaterialsDatabase>().materialsDao() }
    single { MaterialsLocalDataSource(get(), get()) }
    single<MaterialRepository> { MaterialRepositoryImpl(get(), get()) }
}
