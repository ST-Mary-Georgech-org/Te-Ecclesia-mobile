package com.teEcclesia.exams.presentation.screen.adminExamInsights

import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.lookups.domain.model.LookupResponse

interface AdminExamInsightsInteractionListener {
    fun onClickBack()
    fun onRefresh()
    fun onRetryInsights()
    fun onSelectTab(tab: AdminExamInsightsTab)
    fun onClickExportExcel()
    fun onClickImportDirectGrades()
    fun onClickManualGradingExcel()
    fun onClickOpenSubmissions()
    fun onClickOpenPublishSheet()
    fun onDismissPublishSheet()
    fun onPublishVisibilityModeChange(mode: ResultVisibilityMode)
    fun onPublishShowCorrectAnswersChange(show: Boolean)
    fun onPublishNotifyStudentsChange(notify: Boolean)
    fun onConfirmPublishResults()
    fun onClickUnpublishResults()
    fun onConfirmUnpublishResults()
    fun onDismissUnpublishConfirm()
    fun onSearchQueryChange(query: String)
    fun onSelectStatusFilter(status: GradebookStudentStatus?)
    fun onClickYearFilter()
    fun onSelectYearFilter(year: LookupResponse?)
    fun onDismissYearFilterSheet()
    fun onClickSort()
    fun onSelectSort(sort: GradebookSortOption)
    fun onDismissSortSheet()
    fun onLoadMoreGradebook()
    fun onRetryGradebook()
    fun onClickStudent(student: GradebookStudent)
    fun onDismissQuickGradeSheet()
    fun onEditScoreChange(text: String)
    fun onEditAbsentChange(absent: Boolean)
    fun onEditNotesChange(notes: String)
    fun onSaveQuickGradeNow()
    fun onStageQuickGradeToBatch()
    fun onDeleteDirectGrade()
    fun onSaveBatchDirectGrades()
    fun onDiscardBatchDirectGrades()
    fun onSelectSubmissionFilter(filter: AdminSubmissionFilterStatus)
    fun onLoadMoreSubmissions()
    fun onRetrySubmissions()
    fun onClickSubmission(submission: AdminSubmissionSummary)
}
