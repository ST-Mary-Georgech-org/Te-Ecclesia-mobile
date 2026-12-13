package com.teEcclesia.materials.presentation.screen.adminMaterialInsights

import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.MaterialStudentFilterStatus

interface AdminMaterialInsightsInteractionListener {
    fun onClickBack()
    fun onSelectTab(tab: InsightsTab)
    fun onRetryOverview()
    fun onStudentSearchChange(query: String)
    fun onSelectStudentStatus(status: MaterialStudentFilterStatus)
    fun onClickYearFilter()
    fun onSelectYear(year: LookupResponse?)
    fun onDismissYearSheet()
    fun onLoadMoreStudents()
    fun onRetryStudents()
    fun onLoadMoreActivity()
    fun onRetryActivity()
}
