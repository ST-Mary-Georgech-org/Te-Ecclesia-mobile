package com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings

import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.lookups.domain.model.LookupResponse

data class DeaconsSchoolLevelsSettingsUiState(
    val levels: List<LookupResponse> = emptyList(),
    val totalSize: Long = 0,
    val searchQuery: String = "",
    val levelsError: UiText? = null,
    val isAddEditSheetOpen: Boolean = false,
    val editingLevel: LookupResponse? = null,
    val levelNameInput: String = "",
    val isLoading: Boolean = true,
    val isLoadFailed: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPagingLoading: Boolean = false,
    val isLastPage: Boolean = false,
    val isDeleteConfirmSheetOpen: Boolean = false,
    val deletingLevel: LookupResponse? = null,
    val isSaving: Boolean = false,
    val isActionLoading: Boolean = false,
    val saveButtonState: AppButtonState = AppButtonState.Enabled
)
