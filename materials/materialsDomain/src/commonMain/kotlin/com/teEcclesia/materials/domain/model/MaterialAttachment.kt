package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class MaterialAttachment(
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
    val createdAt: LocalDateTime,
    val localOfflinePath: String?
) {
    val isAvailableOffline: Boolean
        get() = localOfflinePath != null
}
