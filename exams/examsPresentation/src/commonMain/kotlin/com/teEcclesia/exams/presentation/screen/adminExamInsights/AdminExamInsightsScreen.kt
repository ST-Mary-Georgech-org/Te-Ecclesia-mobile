package com.teEcclesia.exams.presentation.screen.adminExamInsights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.model.ExamInsights
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.ExamInsightsShimmer
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.GradebookSortSheet
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.GradebookTabContent
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.GradebookYearFilterSheet
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.InsightsTabContent
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.PublishResultsSheet
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.QuickDirectGradeSheet
import com.teEcclesia.exams.presentation.screen.adminExamInsights.components.SubmissionsTabContent
import com.teEcclesia.exams.presentation.shared.components.ExamConfirmDialog
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm_unpublish_results_message
import teecclesia.designsystem.generated.resources.confirm_unpublish_results_title
import teecclesia.designsystem.generated.resources.export_excel_action
import teecclesia.designsystem.generated.resources.failed_to_load_exam_insights
import teecclesia.designsystem.generated.resources.publish_results_action
import teecclesia.designsystem.generated.resources.unpublish_results_action
import teecclesia.designsystem.generated.resources.update_publish_settings

@Composable
fun AdminExamInsightsScreen(
    examId: Long,
    examTitle: String,
    examType: String,
    viewModel: AdminExamInsightsViewModel = koinViewModel(
        parameters = {
            val resolvedType = ExamType.entries.firstOrNull { it.name == examType } ?: ExamType.ONLINE
            parametersOf(examId, examTitle, resolvedType)
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminExamInsightsContent(state = state, listener = viewModel)
}

@Composable
private fun AdminExamInsightsContent(
    state: AdminExamInsightsUiState,
    listener: AdminExamInsightsInteractionListener
) {
    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScreenHeader(
                title = state.examTitle,
                subtitle = state.insights?.levelName,
                onClickBack = listener::onClickBack
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.export_excel_action),
                    onClick = listener::onClickExportExcel,
                    state = if (state.isExportingExcel) AppButtonState.Loading else AppButtonState.Enabled,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(
                        if (state.insights?.resultsPublished == true) {
                            Res.string.update_publish_settings
                        } else {
                            Res.string.publish_results_action
                        }
                    ),
                    onClick = listener::onClickOpenPublishSheet,
                    modifier = Modifier.weight(1f)
                )
            }

            AppSegmentedControl(
                options = state.availableTabs(),
                selectedOption = state.selectedTab,
                onOptionSelected = listener::onSelectTab,
                getName = AdminExamInsightsTab::toLabelResource,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (state.selectedTab) {
                AdminExamInsightsTab.INSIGHTS -> {
                    when {
                        state.isLoadingInsights -> {
                            ExamInsightsShimmer(modifier = Modifier.weight(1f))
                        }

                        state.isInsightsError || state.insights == null -> {
                            ExamsErrorState(
                                message = stringResource(Res.string.failed_to_load_exam_insights),
                                onRetry = listener::onRetryInsights,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        else -> {
                            InsightsTabContent(
                                insights = state.insights,
                                onClickPublishOrEdit = listener::onClickOpenPublishSheet,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                AdminExamInsightsTab.GRADEBOOK -> {
                    GradebookTabContent(
                        students = state.gradebookStudents,
                        searchQuery = state.searchQuery,
                        selectedStatusFilter = state.selectedStatusFilter,
                        selectedYearFilter = state.selectedYearFilter,
                        selectedSort = state.selectedSort,
                        pendingDirectGrades = state.pendingDirectGrades,
                        isLoading = state.isLoadingGradebook,
                        isLoadingMore = state.isLoadingMoreGradebook,
                        isError = state.isGradebookError,
                        isSavingBatch = state.isSavingDirectGrades,
                        onSearchQueryChange = listener::onSearchQueryChange,
                        onSelectStatusFilter = listener::onSelectStatusFilter,
                        onClickYearFilter = listener::onClickYearFilter,
                        onClickSort = listener::onClickSort,
                        onClickImportDirectGrades = listener::onClickImportDirectGrades,
                        onLoadMore = listener::onLoadMoreGradebook,
                        onRetry = listener::onRetryGradebook,
                        onClickStudent = listener::onClickStudent,
                        onSaveBatchDirectGrades = listener::onSaveBatchDirectGrades,
                        onDiscardBatchDirectGrades = listener::onDiscardBatchDirectGrades,
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminExamInsightsTab.SUBMISSIONS -> {
                    SubmissionsTabContent(
                        submissions = state.submissions,
                        totalSubmissions = state.submissionsTotalCount,
                        pendingReviewCount = state.submissionsPendingReviewCount,
                        archivedCount = state.submissionsArchivedCount,
                        selectedFilter = state.selectedSubmissionFilter,
                        isLoading = state.isLoadingSubmissions,
                        isLoadingMore = state.isLoadingMoreSubmissions,
                        isError = state.isSubmissionsError,
                        onSelectFilter = listener::onSelectSubmissionFilter,
                        onLoadMore = listener::onLoadMoreSubmissions,
                        onRetry = listener::onRetrySubmissions,
                        onClickSubmission = listener::onClickSubmission,
                        onClickManualGradingExcel = listener::onClickManualGradingExcel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    PublishResultsSheet(
        isVisible = state.isPublishSheetVisible,
        examType = state.examType,
        isAlreadyPublished = state.insights?.resultsPublished == true,
        pendingReviewCount = state.insights?.pendingReviewCount ?: 0,
        visibilityMode = state.publishVisibilityMode,
        showCorrectAnswers = state.publishShowCorrectAnswers,
        notifyStudents = state.publishNotifyStudents,
        isPublishing = state.isPublishingResults,
        onVisibilityModeChange = listener::onPublishVisibilityModeChange,
        onShowCorrectAnswersChange = listener::onPublishShowCorrectAnswersChange,
        onNotifyStudentsChange = listener::onPublishNotifyStudentsChange,
        onConfirmPublish = listener::onConfirmPublishResults,
        onClickUnpublish = listener::onClickUnpublishResults,
        onDismiss = listener::onDismissPublishSheet
    )

    QuickDirectGradeSheet(
        student = state.editingStudent,
        scoreText = state.editScoreText,
        absent = state.editAbsent,
        notes = state.editNotes,
        maxScore = state.maxScore(),
        validationError = state.editScoreValidationError(),
        isSaving = state.isSavingDirectGrades,
        isDeleting = state.isDeletingDirectGrade,
        isSaveEnabled = state.isQuickSaveEnabled(),
        onScoreChange = listener::onEditScoreChange,
        onAbsentChange = listener::onEditAbsentChange,
        onNotesChange = listener::onEditNotesChange,
        onSaveNow = listener::onSaveQuickGradeNow,
        onStageToBatch = listener::onStageQuickGradeToBatch,
        onDeleteDirectGrade = listener::onDeleteDirectGrade,
        onDismiss = listener::onDismissQuickGradeSheet
    )

    GradebookYearFilterSheet(
        isVisible = state.isYearFilterSheetVisible,
        years = state.availableYears,
        selectedYear = state.selectedYearFilter,
        onSelectYear = listener::onSelectYearFilter,
        onDismiss = listener::onDismissYearFilterSheet
    )

    GradebookSortSheet(
        isVisible = state.isSortSheetVisible,
        selectedSort = state.selectedSort,
        onSelectSort = listener::onSelectSort,
        onDismiss = listener::onDismissSortSheet
    )

    ExamConfirmDialog(
        isVisible = state.isUnpublishConfirmVisible,
        title = stringResource(Res.string.confirm_unpublish_results_title),
        message = stringResource(Res.string.confirm_unpublish_results_message),
        confirmText = stringResource(Res.string.unpublish_results_action),
        isDestructive = true,
        onConfirm = listener::onConfirmUnpublishResults,
        onDismiss = listener::onDismissUnpublishConfirm
    )
}

@Preview
@Composable
private fun AdminExamInsightsScreenPreview() {
    Theme {
        AdminExamInsightsContent(
            state = AdminExamInsightsUiState(
                examId = 1L,
                examTitle = "امتحان الألحان",
                examType = ExamType.DIRECT_GRADE,
                isLoadingInsights = false,
                insights = ExamInsights(
                    examId = 1L,
                    examTitle = "امتحان الألحان",
                    examType = ExamType.DIRECT_GRADE,
                    levelName = "المستوى الأول",
                    totalScore = 20.0,
                    passingScore = 10.0,
                    usingDefaultPassingScore = true,
                    resultsPublished = false,
                    resultsPublishedAt = null,
                    resultVisibilityMode = ResultVisibilityMode.SCORE_ONLY,
                    showCorrectAnswers = false,
                    eligibleCount = 30,
                    submittedOnlineCount = 0,
                    directGradedCount = 25,
                    gradedCount = 25,
                    pendingReviewCount = 0,
                    inProgressCount = 0,
                    absentCount = 2,
                    notSubmittedCount = 3,
                    archivedCount = 0,
                    averageScore = 16.0,
                    averagePercentage = 80.0,
                    medianScore = 16.5,
                    highestScore = 20.0,
                    lowestScore = 9.0,
                    passedCount = 23,
                    failedCount = 2,
                    passRatePercentage = 92.0,
                    scoreDistribution = emptyList()
                )
            ),
            listener = object : AdminExamInsightsInteractionListener {
                override fun onClickBack() = Unit
                override fun onRefresh() = Unit
                override fun onRetryInsights() = Unit
                override fun onSelectTab(tab: AdminExamInsightsTab) = Unit
                override fun onClickExportExcel() = Unit
                override fun onClickImportDirectGrades() = Unit
                override fun onClickManualGradingExcel() = Unit
                override fun onClickOpenSubmissions() = Unit
                override fun onClickOpenPublishSheet() = Unit
                override fun onDismissPublishSheet() = Unit
                override fun onPublishVisibilityModeChange(mode: ResultVisibilityMode) = Unit
                override fun onPublishShowCorrectAnswersChange(show: Boolean) = Unit
                override fun onPublishNotifyStudentsChange(notify: Boolean) = Unit
                override fun onConfirmPublishResults() = Unit
                override fun onClickUnpublishResults() = Unit
                override fun onConfirmUnpublishResults() = Unit
                override fun onDismissUnpublishConfirm() = Unit
                override fun onSearchQueryChange(query: String) = Unit
                override fun onSelectStatusFilter(status: GradebookStudentStatus?) = Unit
                override fun onClickYearFilter() = Unit
                override fun onSelectYearFilter(year: LookupResponse?) = Unit
                override fun onDismissYearFilterSheet() = Unit
                override fun onClickSort() = Unit
                override fun onSelectSort(sort: GradebookSortOption) = Unit
                override fun onDismissSortSheet() = Unit
                override fun onLoadMoreGradebook() = Unit
                override fun onRetryGradebook() = Unit
                override fun onClickStudent(student: GradebookStudent) = Unit
                override fun onDismissQuickGradeSheet() = Unit
                override fun onEditScoreChange(text: String) = Unit
                override fun onEditAbsentChange(absent: Boolean) = Unit
                override fun onEditNotesChange(notes: String) = Unit
                override fun onSaveQuickGradeNow() = Unit
                override fun onStageQuickGradeToBatch() = Unit
                override fun onDeleteDirectGrade() = Unit
                override fun onSaveBatchDirectGrades() = Unit
                override fun onDiscardBatchDirectGrades() = Unit
                override fun onSelectSubmissionFilter(filter: AdminSubmissionFilterStatus) = Unit
                override fun onLoadMoreSubmissions() = Unit
                override fun onRetrySubmissions() = Unit
                override fun onClickSubmission(submission: AdminSubmissionSummary) = Unit
            }
        )
    }
}
