package com.teEcclesia.materials.domain.model

data class AttachmentInsight(
    val attachmentId: Long,
    val title: String,
    val attachmentType: MaterialAttachmentType,
    val uniqueViewers: Long,
    val totalOpens: Long,
    val uniqueDownloaders: Long,
    val totalDownloads: Long
)
