package com.teEcclesia.materials.presentation.screen.adminLevelMaterials

import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.MaterialStatus

data class AdminLevelMaterialsUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val materials: List<AdminMaterial> = emptyList(),
    val selectedStatus: MaterialStatus? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)
