package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_materials")
data class CachedMaterialEntity(
    @PrimaryKey
    val id: Long,
    val title: String,
    val description: String?,
    val levelId: Long,
    val levelName: String,
    val topicId: Long?,
    val topicName: String?,
    val lessonId: Long?,
    val lessonName: String?,
    val linkedExamId: Long?,
    val linkedExamTitle: String?,
    val pinnedByAdmin: Boolean,
    val publishedAt: String?,
    val studied: Boolean,
    val bookmarked: Boolean,
    val openCount: Int
)
