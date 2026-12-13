package com.teEcclesia.materials.domain.model

import com.teEcclesia.shared.domain.utils.PagedData

data class StorageUsage(
    val usedBytes: Long,
    val maxBytes: Long,
    val usagePercent: Double,
    val warningThresholdPercent: Int,
    val warningReached: Boolean,
    val quotaExceeded: Boolean,
    val largestAttachments: PagedData<LargestAttachment>
)
