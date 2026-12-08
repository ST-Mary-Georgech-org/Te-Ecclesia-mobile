package com.teEcclesia.exams.presentation.screen.adminExamLevels

import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount

data class AdminExamLevelsUiState(
    val levels: List<DeaconsSchoolLevelWithExamCount> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)

