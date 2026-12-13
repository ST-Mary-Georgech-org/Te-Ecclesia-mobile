package com.teEcclesia.materials.data.dataSource.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialLinkProvider

@Entity(tableName = "cached_attachments")
data class CachedAttachmentEntity(
    @PrimaryKey
    val id: Long,
    val materialId: Long,
    val attachmentType: MaterialAttachmentType,
    val title: String,
    val displayOrder: Int,
    val fileUrl: String?,
    val externalUrl: String?,
    val linkProvider: MaterialLinkProvider?,
    val originalFileName: String?,
    val mimeType: String?,
    val fileSizeBytes: Long,
    val durationSeconds: Int?,
    val createdAt: String,
    val localOfflinePath: String?
)
