package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.LargestAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LargestAttachmentDto(
    @SerialName("attachmentId")
    val attachmentId: Long,
    @SerialName("materialId")
    val materialId: Long,
    @SerialName("materialTitle")
    val materialTitle: String,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("levelName")
    val levelName: String,
    @SerialName("attachmentTitle")
    val attachmentTitle: String,
    @SerialName("attachmentType")
    val attachmentType: MaterialAttachmentType,
    @SerialName("originalFileName")
    val originalFileName: String?,
    @SerialName("fileSizeBytes")
    val fileSizeBytes: Long,
    @SerialName("createdAt")
    val createdAt: String
)

fun LargestAttachmentDto.toDomain(): LargestAttachment {
    return LargestAttachment(
        attachmentId = attachmentId,
        materialId = materialId,
        materialTitle = materialTitle,
        levelId = levelId,
        levelName = levelName,
        attachmentTitle = attachmentTitle,
        attachmentType = attachmentType,
        originalFileName = originalFileName,
        fileSizeBytes = fileSizeBytes,
        createdAt = createdAt.toLocalDateTimeOrDefault()
    )
}
