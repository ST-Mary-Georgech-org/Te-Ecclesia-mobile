package com.teEcclesia.materials.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduleMaterialRequestDto(
    @SerialName("scheduledPublishAt")
    val scheduledPublishAt: String,
    @SerialName("notifyOnPublish")
    val notifyOnPublish: Boolean
)
