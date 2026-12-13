package com.teEcclesia.exams.presentation.screen.adminExamLevels

import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.my_study
import teecclesia.designsystem.generated.resources.study_management

data class AdminExamLevelsUiState(
    val levels: List<DeaconsSchoolLevelWithExamCount> = emptyList(),
    val isAdmin: Boolean = false,
    val showRoleSwitcher: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)

fun ExamsRoleTab.toLabelResource(): StringResource {
    return when (this) {
        ExamsRoleTab.MANAGE_EXAMS -> Res.string.study_management
        ExamsRoleTab.MY_EXAMS -> Res.string.my_study
    }
}

