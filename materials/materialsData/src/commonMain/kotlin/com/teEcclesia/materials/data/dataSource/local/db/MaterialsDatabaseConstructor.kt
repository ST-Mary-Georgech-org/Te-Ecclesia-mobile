package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.RoomDatabaseConstructor

@Suppress("KotlinNoActualForExpect")
expect object MaterialsDatabaseConstructor : RoomDatabaseConstructor<MaterialsDatabase> {
    override fun initialize(): MaterialsDatabase
}
