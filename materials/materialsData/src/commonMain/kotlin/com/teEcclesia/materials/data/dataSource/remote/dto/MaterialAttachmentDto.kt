package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialLinkProvider
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialAttachmentDto(
    @SerialName("id")
    val id: Long,
    @SerialName("materialId")
    val materialId: Long,
    @SerialName("attachmentType")
    val attachmentType: MaterialAttachmentType,
    @SerialName("title")
    val title: String,
    @SerialName("displayOrder")
    val displayOrder: Int,
    @SerialName("fileUrl")
    val fileUrl: String?,
    @SerialName("externalUrl")
    val externalUrl: String?,
    @SerialName("linkProvider")
    val linkProvider: MaterialLinkProvider?,
    @SerialName("originalFileName")
    val originalFileName: String?,
    @SerialName("mimeType")
    val mimeType: String?,
    @SerialName("fileSizeBytes")
    val fileSizeBytes: Long,
    @SerialName("durationSeconds")
    val durationSeconds: Int?,
    @SerialName("createdAt")
    val createdAt: String
)

fun MaterialAttachmentDto.toDomain(localOfflinePath: String? = null): MaterialAttachment {
    return MaterialAttachment(
        id = id,
        materialId = materialId,
        attachmentType = attachmentType,
        title = title,
        displayOrder = displayOrder,
        fileUrl = fileUrl,
        externalUrl = externalUrl,
        linkProvider = linkProvider,
        originalFileName = originalFileName,
        mimeType = mimeType,
        fileSizeBytes = fileSizeBytes,
        durationSeconds = durationSeconds,
        createdAt = createdAt.toLocalDateTimeOrDefault(),
        localOfflinePath = localOfflinePath
    )
}
