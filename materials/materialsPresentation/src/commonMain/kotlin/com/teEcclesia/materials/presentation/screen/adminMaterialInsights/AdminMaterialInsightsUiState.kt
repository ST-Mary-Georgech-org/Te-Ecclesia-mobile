package com.teEcclesia.materials.presentation.screen.adminMaterialInsights

import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.MaterialActivityLog
import com.teEcclesia.materials.domain.model.MaterialInsightsOverview
import com.teEcclesia.materials.domain.model.MaterialStudentFilterStatus
import com.teEcclesia.materials.domain.model.MaterialStudentInsight

data class AdminMaterialInsightsUiState(
    val materialId: Long = 0L,
    val materialTitle: String = "",
    val selectedTab: InsightsTab = InsightsTab.OVERVIEW,
    val overview: MaterialInsightsOverview? = null,
    val isLoadingOverview: Boolean = true,
    val isOverviewError: Boolean = false,
    val availableYears: List<LookupResponse> = emptyList(),
    val selectedYear: LookupResponse? = null,
    val selectedStudentStatus: MaterialStudentFilterStatus = MaterialStudentFilterStatus.ALL,
    val studentSearchQuery: String = "",
    val students: List<MaterialStudentInsight> = emptyList(),
    val isLoadingStudents: Boolean = false,
    val isLoadingMoreStudents: Boolean = false,
    val isStudentsError: Boolean = false,
    val hasLoadedStudentsOnce: Boolean = false,
    val isYearSheetVisible: Boolean = false,
    val activityLogs: List<MaterialActivityLog> = emptyList(),
    val isLoadingActivity: Boolean = false,
    val isLoadingMoreActivity: Boolean = false,
    val isActivityError: Boolean = false,
    val hasLoadedActivityOnce: Boolean = false
)
