package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ResourceLinkInteractionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecordResourceInteractionRequestDto(
    @SerialName("interactionType")
    val interactionType: ResourceLinkInteractionType,
    @SerialName("occurredAt")
    val occurredAt: String?
)
