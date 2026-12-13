package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_pinned_materials")
data class LocalPinnedMaterialEntity(
    @PrimaryKey
    val materialId: Long,
    val pinnedAtEpochMillis: Long
)
