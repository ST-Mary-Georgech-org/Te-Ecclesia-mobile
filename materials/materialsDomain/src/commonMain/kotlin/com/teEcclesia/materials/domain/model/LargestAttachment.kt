package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class LargestAttachment(
    val attachmentId: Long,
    val materialId: Long,
    val materialTitle: String,
    val levelId: Long,
    val levelName: String,
    val attachmentTitle: String,
    val attachmentType: MaterialAttachmentType,
    val originalFileName: String?,
    val fileSizeBytes: Long,
    val createdAt: LocalDateTime
)
