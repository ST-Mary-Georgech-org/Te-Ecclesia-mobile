package com.teEcclesia.materials.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OfflineSyncResponseDto(
    @SerialName("removedMaterialIds")
    val removedMaterialIds: List<Long> = emptyList(),
    @SerialName("removedAttachmentIds")
    val removedAttachmentIds: List<Long> = emptyList()
)
