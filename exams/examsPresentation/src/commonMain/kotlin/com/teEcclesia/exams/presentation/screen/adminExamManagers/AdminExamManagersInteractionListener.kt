package com.teEcclesia.exams.presentation.screen.adminExamManagers

import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.lookups.domain.model.LookupResponse

interface AdminExamManagersInteractionListener {
    fun onClickBack()
    fun onRefresh()
    fun onRetry()
    fun onLoadMoreManagers()
    fun onSearchQueryChange(query: String)
    fun onClickManager(manager: ExamManager)
    fun onDismissEditSheet()
    fun onEditCanManageExamsChange(enabled: Boolean)
    fun onEditCanManageMaterialsChange(enabled: Boolean)
    fun onEditCanManageAllLevelsChange(allLevels: Boolean)
    fun onToggleEditLevel(level: LookupResponse)
    fun onRetryLoadLevels()
    fun onClickSavePermissions()
    fun onClickAddServant()
    fun onDismissAddSheet()
    fun onAddSearchQueryChange(query: String)
    fun onLoadMoreServants()
    fun onRetryServants()
    fun onSelectServantToEdit(servant: ExamManager)
}
