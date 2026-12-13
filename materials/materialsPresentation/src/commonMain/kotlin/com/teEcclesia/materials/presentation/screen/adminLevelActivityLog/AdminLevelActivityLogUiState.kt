package com.teEcclesia.materials.presentation.screen.adminLevelActivityLog

import com.teEcclesia.materials.domain.model.MaterialActivityLog

data class AdminLevelActivityLogUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val logs: List<MaterialActivityLog> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)
