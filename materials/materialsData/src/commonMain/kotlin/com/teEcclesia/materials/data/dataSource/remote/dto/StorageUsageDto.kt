package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.StorageUsage
import com.teEcclesia.shared.data.dataSource.remote.dto.BasePagedData
import com.teEcclesia.shared.data.dataSource.remote.dto.toPagedData
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StorageUsageDto(
    @SerialName("usedBytes")
    val usedBytes: Long,
    @SerialName("maxBytes")
    val maxBytes: Long,
    @SerialName("usagePercent")
    val usagePercent: Double,
    @SerialName("warningThresholdPercent")
    val warningThresholdPercent: Int,
    @SerialName("warningReached")
    val warningReached: Boolean,
    @SerialName("quotaExceeded")
    val quotaExceeded: Boolean,
    @SerialName("largestAttachments")
    val largestAttachments: BasePagedData<LargestAttachmentDto>
)

fun StorageUsageDto.toDomain(): StorageUsage {
    return StorageUsage(
        usedBytes = usedBytes,
        maxBytes = maxBytes,
        usagePercent = usagePercent,
        warningThresholdPercent = warningThresholdPercent,
        warningReached = warningReached,
        quotaExceeded = quotaExceeded,
        largestAttachments = largestAttachments.toPagedData { it.toDomain() }
    )
}
