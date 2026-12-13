package com.teEcclesia.exams.presentation.screen.adminExamManagers

import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.lookups.domain.model.LookupResponse

data class AdminExamManagersUiState(
    val managers: List<ExamManager> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false,
    val availableLevels: List<LookupResponse> = emptyList(),
    val isLoadingLevels: Boolean = false,
    val isLevelsError: Boolean = false,
    val editingManager: ExamManager? = null,
    val editCanManageExams: Boolean = false,
    val editCanManageMaterials: Boolean = false,
    val editCanManageAllLevels: Boolean = false,
    val editSelectedLevelIds: Set<Long> = emptySet(),
    val isSavingPermissions: Boolean = false,
    val isAddSheetVisible: Boolean = false,
    val addSearchQuery: String = "",
    val allServants: List<ExamManager> = emptyList(),
    val isLoadingServants: Boolean = false,
    val isLoadingMoreServants: Boolean = false,
    val isServantsError: Boolean = false
)

fun AdminExamManagersUiState.isEditLevelsRequiredError(): Boolean {
    return (editCanManageExams || editCanManageMaterials) && !editCanManageAllLevels && editSelectedLevelIds.isEmpty()
}

fun AdminExamManagersUiState.isSavePermissionsEnabled(): Boolean {
    return !isSavingPermissions && !isEditLevelsRequiredError()
}
