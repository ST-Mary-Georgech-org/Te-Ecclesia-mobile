package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CachedMaterialEntity::class,
        CachedAttachmentEntity::class,
        LocalPinnedMaterialEntity::class
    ],
    version = 2
)
@TypeConverters(MaterialsTypeConverters::class)
@ConstructedBy(MaterialsDatabaseConstructor::class)
abstract class MaterialsDatabase : RoomDatabase() {
    abstract fun materialsDao(): MaterialsDao

    companion object {
        const val DATABASE_NAME = "te_ecclesia_materials.db"
    }
}
