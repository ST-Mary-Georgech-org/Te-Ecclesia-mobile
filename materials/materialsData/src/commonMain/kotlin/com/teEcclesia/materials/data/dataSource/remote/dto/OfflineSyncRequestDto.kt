package com.teEcclesia.materials.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OfflineSyncRequestDto(
    @SerialName("materialIds")
    val materialIds: List<Long>,
    @SerialName("attachmentIds")
    val attachmentIds: List<Long>
)
