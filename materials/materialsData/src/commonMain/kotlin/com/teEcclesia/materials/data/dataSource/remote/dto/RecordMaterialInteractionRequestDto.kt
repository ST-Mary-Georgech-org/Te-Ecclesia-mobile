package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialInteractionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecordMaterialInteractionRequestDto(
    @SerialName("interactionType")
    val interactionType: MaterialInteractionType,
    @SerialName("attachmentId")
    val attachmentId: Long?
)
