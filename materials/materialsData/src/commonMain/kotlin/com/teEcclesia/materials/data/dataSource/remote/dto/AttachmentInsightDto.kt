package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.AttachmentInsight
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AttachmentInsightDto(
    @SerialName("attachmentId")
    val attachmentId: Long,
    @SerialName("title")
    val title: String,
    @SerialName("attachmentType")
    val attachmentType: MaterialAttachmentType,
    @SerialName("uniqueViewers")
    val uniqueViewers: Long,
    @SerialName("totalOpens")
    val totalOpens: Long,
    @SerialName("uniqueDownloaders")
    val uniqueDownloaders: Long,
    @SerialName("totalDownloads")
    val totalDownloads: Long
)

fun AttachmentInsightDto.toDomain(): AttachmentInsight {
    return AttachmentInsight(
        attachmentId = attachmentId,
        title = title,
        attachmentType = attachmentType,
        uniqueViewers = uniqueViewers,
        totalOpens = totalOpens,
        uniqueDownloaders = uniqueDownloaders,
        totalDownloads = totalDownloads
    )
}
