package com.teEcclesia.materials.presentation.screen.adminStorageUsage

import com.teEcclesia.materials.domain.model.LargestAttachment
import com.teEcclesia.materials.domain.model.StorageUsage

data class AdminStorageUsageUiState(
    val usage: StorageUsage? = null,
    val largestAttachments: List<LargestAttachment> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)
