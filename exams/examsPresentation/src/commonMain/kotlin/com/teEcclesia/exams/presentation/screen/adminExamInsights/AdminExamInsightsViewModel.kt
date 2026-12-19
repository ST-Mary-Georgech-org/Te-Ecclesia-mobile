package com.teEcclesia.exams.presentation.screen.adminExamInsights

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.api.AdminExamSubmissionsRoute
import com.teEcclesia.exams.api.AdminGradeSubmissionRoute
import com.teEcclesia.exams.api.AdminImportDirectGradesRoute
import com.teEcclesia.exams.api.AdminImportManualGradesRoute
import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.model.AttemptEntrySource
import com.teEcclesia.exams.domain.model.DirectGradeEntryParam
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.domain.model.PublishExamResultsParam
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.domain.validation.DirectGradeValidator
import com.teEcclesia.exams.presentation.screen.adminExamSubmissions.AdminExamSubmissionsViewModel.Companion.SUBMISSION_GRADED
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.designsystem.utils.ExcelFileSaver
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.direct_grade_deleted_successfully
import teecclesia.designsystem.generated.resources.direct_grades_saved_successfully
import teecclesia.designsystem.generated.resources.excel_exported_successfully
import teecclesia.designsystem.generated.resources.failed_to_delete_direct_grade
import teecclesia.designsystem.generated.resources.failed_to_export_excel
import teecclesia.designsystem.generated.resources.failed_to_load_exam_insights
import teecclesia.designsystem.generated.resources.failed_to_load_gradebook
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.failed_to_publish_results
import teecclesia.designsystem.generated.resources.failed_to_save_direct_grades
import teecclesia.designsystem.generated.resources.failed_to_unpublish_results
import teecclesia.designsystem.generated.resources.results_published_successfully
import teecclesia.designsystem.generated.resources.results_unpublished_successfully
import kotlin.time.Duration.Companion.milliseconds

class AdminExamInsightsViewModel(
    private val examId: Long,
    examTitle: String,
    examType: ExamType,
    private val examRepository: ExamRepository,
    private val lookupRepository: LookupRepository
) : BaseViewModel<AdminExamInsightsUiState>(
    AdminExamInsightsUiState(
        examId = examId,
        examTitle = examTitle,
        examType = examType
    )
), AdminExamInsightsInteractionListener {

    private var searchDebounceJob: Job? = null
    private var hasLoadedGradebookOnce = false
    private var hasLoadedSubmissionsOnce = false

    private val submissionsPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val filter = state.value.selectedSubmissionFilter
            val result = examRepository.getExamSubmissions(
                examId = examId,
                status = filter,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            )
            updateState {
                it.copy(
                    submissionsTotalCount = result.totalSubmissions,
                    submissionsPendingReviewCount = result.pendingReviewCount,
                    submissionsArchivedCount = result.archivedCount
                )
            }
            result.submissions.toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    submissions = current.submissions + pagedData.data,
                    isLoadingSubmissions = false,
                    isLoadingMoreSubmissions = false,
                    isSubmissionsError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.submissions.isEmpty()) {
                    current.copy(isLoadingSubmissions = loading)
                } else {
                    current.copy(isLoadingMoreSubmissions = loading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.submissions.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingSubmissions = false,
                    isLoadingMoreSubmissions = false,
                    isSubmissionsError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_submissions),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(submissions = emptyList(), isSubmissionsError = false) }
        }
    )

    private val gradebookPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            examRepository.getExamGradebook(
                examId = examId,
                status = current.selectedStatusFilter,
                yearId = current.selectedYearFilter?.id,
                search = current.searchQuery.trim().ifEmpty { null },
                sort = current.selectedSort,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    gradebookStudents = current.gradebookStudents + pagedData.data,
                    isLoadingGradebook = false,
                    isLoadingMoreGradebook = false,
                    isGradebookError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.gradebookStudents.isEmpty()) {
                    current.copy(isLoadingGradebook = loading)
                } else {
                    current.copy(isLoadingMoreGradebook = loading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.gradebookStudents.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingGradebook = false,
                    isLoadingMoreGradebook = false,
                    isGradebookError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_gradebook),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(gradebookStudents = emptyList(), isGradebookError = false) }
        }
    )

    init {
        loadInsights()
        loadYears()
        listenForNavigationResults()
    }

    private fun listenForNavigationResults() {
        viewModelScope.launch {
            getResult<Boolean>(DIRECT_GRADES_IMPORTED, consume = true).collectLatest { imported ->
                if (imported == true) {
                    refreshAll()
                }
            }
        }
        viewModelScope.launch {
            getResult<Boolean>(SUBMISSION_GRADED, consume = true).collectLatest { graded ->
                if (graded == true) {
                    refreshAll()
                }
            }
        }
    }

    private fun refreshAll() {
        loadInsights()
        if (hasLoadedGradebookOnce) {
            gradebookPaginator.reset()
        }
        if (hasLoadedSubmissionsOnce) {
            submissionsPaginator.reset()
        }
    }

    private fun loadYears() {
        launch(
            block = {
                val years = lookupRepository.getDeaconsSchoolYears(
                    query = null,
                    pageQuery = PageQuery(page = 0, size = YEARS_PAGE_SIZE)
                ).data
                updateState { it.copy(availableYears = years) }
            },
            onException = {}
        )
    }

    private fun loadInsights() {
        updateState { current ->
            current.copy(
                isLoadingInsights = current.insights == null,
                isInsightsError = false
            )
        }
        launch(
            block = {
                val insights = examRepository.getExamInsights(examId)
                updateState {
                    it.copy(
                        insights = insights,
                        examTitle = insights.examTitle,
                        examType = insights.examType,
                        isLoadingInsights = false,
                        isRefreshing = false,
                        isInsightsError = false
                    )
                }
            },
            onException = { throwable ->
                val hadData = state.value.insights != null
                updateState {
                    it.copy(
                        isLoadingInsights = false,
                        isRefreshing = false,
                        isInsightsError = !hadData
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_exam_insights),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        refreshAll()
    }

    override fun onRetryInsights() {
        loadInsights()
    }

    override fun onSelectTab(tab: AdminExamInsightsTab) {
        updateState { it.copy(selectedTab = tab) }
        if (tab == AdminExamInsightsTab.GRADEBOOK && !hasLoadedGradebookOnce) {
            hasLoadedGradebookOnce = true
            gradebookPaginator.reset()
        }
        if (tab == AdminExamInsightsTab.SUBMISSIONS && !hasLoadedSubmissionsOnce) {
            hasLoadedSubmissionsOnce = true
            submissionsPaginator.reset()
        }
    }

    override fun onClickExportExcel() {
        if (state.value.isExportingExcel) return
        updateState { it.copy(isExportingExcel = true) }
        launch(
            block = {
                val bytes = examRepository.exportExamExcel(examId)
                val saved = ExcelFileSaver.saveExcelFile(
                    suggestedName = ExcelFileSaver.buildSafeFileName(
                        title = state.value.examTitle,
                        fallback = "exam-$examId",
                        suffix = "grades"
                    ),
                    bytes = bytes
                )
                updateState { it.copy(isExportingExcel = false) }
                if (saved) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.excel_exported_successfully),
                        isSuccess = true
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isExportingExcel = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_export_excel),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickImportDirectGrades() {
        val current = state.value
        navigate(
            AdminImportDirectGradesRoute(
                examId = examId,
                examTitle = current.examTitle,
                maxScore = current.maxScore()
            )
        )
    }

    override fun onClickManualGradingExcel() {
        navigate(
            AdminImportManualGradesRoute(
                examId = examId,
                examTitle = state.value.examTitle
            )
        )
    }

    override fun onClickOpenSubmissions() {
        navigate(
            AdminExamSubmissionsRoute(
                examId = examId,
                examTitle = state.value.examTitle
            )
        )
    }

    override fun onClickOpenPublishSheet() {
        val insights = state.value.insights
        updateState {
            it.copy(
                isPublishSheetVisible = true,
                publishVisibilityMode = insights?.resultVisibilityMode ?: ResultVisibilityMode.SCORE_ONLY,
                publishShowCorrectAnswers = insights?.showCorrectAnswers ?: false,
                publishNotifyStudents = !(insights?.resultsPublished ?: false)
            )
        }
    }

    override fun onDismissPublishSheet() {
        if (state.value.isPublishingResults) return
        updateState { it.copy(isPublishSheetVisible = false) }
    }

    override fun onPublishVisibilityModeChange(mode: ResultVisibilityMode) {
        updateState {
            it.copy(
                publishVisibilityMode = mode,
                publishShowCorrectAnswers = if (mode == ResultVisibilityMode.SCORE_ONLY) {
                    false
                } else {
                    it.publishShowCorrectAnswers
                }
            )
        }
    }

    override fun onPublishShowCorrectAnswersChange(show: Boolean) {
        updateState { it.copy(publishShowCorrectAnswers = show) }
    }

    override fun onPublishNotifyStudentsChange(notify: Boolean) {
        updateState { it.copy(publishNotifyStudents = notify) }
    }

    override fun onConfirmPublishResults() {
        val current = state.value
        if (current.isPublishingResults) return
        updateState { it.copy(isPublishingResults = true) }
        launch(
            block = {
                examRepository.publishExamResults(
                    examId = examId,
                    param = PublishExamResultsParam(
                        visibilityMode = current.publishVisibilityMode,
                        showCorrectAnswers = current.publishShowCorrectAnswers,
                        notifyStudents = current.publishNotifyStudents
                    )
                )
                updateState {
                    it.copy(
                        isPublishingResults = false,
                        isPublishSheetVisible = false
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.results_published_successfully),
                    isSuccess = true
                )
                loadInsights()
            },
            onException = { throwable ->
                updateState { it.copy(isPublishingResults = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_publish_results),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickUnpublishResults() {
        updateState { it.copy(isUnpublishConfirmVisible = true) }
    }

    override fun onDismissUnpublishConfirm() {
        updateState { it.copy(isUnpublishConfirmVisible = false) }
    }

    override fun onConfirmUnpublishResults() {
        if (state.value.isPublishingResults) return
        updateState { it.copy(isPublishingResults = true, isUnpublishConfirmVisible = false) }
        launch(
            block = {
                examRepository.unpublishExamResults(examId)
                updateState {
                    it.copy(
                        isPublishingResults = false,
                        isPublishSheetVisible = false
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.results_unpublished_successfully),
                    isSuccess = true
                )
                loadInsights()
            },
            onException = { throwable ->
                updateState { it.copy(isPublishingResults = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_unpublish_results),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            gradebookPaginator.reset()
        }
    }

    override fun onSelectStatusFilter(status: GradebookStudentStatus?) {
        updateState { it.copy(selectedStatusFilter = status) }
        gradebookPaginator.reset()
    }

    override fun onClickYearFilter() {
        updateState { it.copy(isYearFilterSheetVisible = true) }
    }

    override fun onSelectYearFilter(year: LookupResponse?) {
        updateState { it.copy(selectedYearFilter = year, isYearFilterSheetVisible = false) }
        gradebookPaginator.reset()
    }

    override fun onDismissYearFilterSheet() {
        updateState { it.copy(isYearFilterSheetVisible = false) }
    }

    override fun onClickSort() {
        updateState { it.copy(isSortSheetVisible = true) }
    }

    override fun onSelectSort(sort: GradebookSortOption) {
        updateState { it.copy(selectedSort = sort, isSortSheetVisible = false) }
        gradebookPaginator.reset()
    }

    override fun onDismissSortSheet() {
        updateState { it.copy(isSortSheetVisible = false) }
    }

    override fun onLoadMoreGradebook() {
        gradebookPaginator.loadNextItems()
    }

    override fun onRetryGradebook() {
        gradebookPaginator.reset()
    }

    override fun onClickStudent(student: GradebookStudent) {
        val isOnlineSubmission = student.entrySource == AttemptEntrySource.ONLINE_SUBMISSION &&
            student.attemptId != null &&
            student.status != GradebookStudentStatus.NOT_SUBMITTED

        if (isOnlineSubmission) {
            val attemptId = student.attemptId ?: return
            navigate(
                AdminGradeSubmissionRoute(
                    examId = examId,
                    attemptId = attemptId,
                    studentName = student.studentName
                )
            )
            return
        }

        val staged = state.value.pendingDirectGrades[student.studentId]
        val initialScore = staged?.scoreText ?: student.score?.formatScore().orEmpty()
        val initialAbsent = staged?.absent ?: (student.status == GradebookStudentStatus.ABSENT)
        val initialNotes = staged?.notes ?: student.graderNotes.orEmpty()

        updateState {
            it.copy(
                editingStudent = student,
                editScoreText = initialScore,
                editAbsent = initialAbsent,
                editNotes = initialNotes
            )
        }
    }

    override fun onDismissQuickGradeSheet() {
        if (state.value.isSavingDirectGrades || state.value.isDeletingDirectGrade) return
        updateState { it.copy(editingStudent = null) }
    }

    override fun onEditScoreChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateState { it.copy(editScoreText = filtered) }
        }
    }

    override fun onEditAbsentChange(absent: Boolean) {
        updateState { it.copy(editAbsent = absent) }
    }

    override fun onEditNotesChange(notes: String) {
        updateState { it.copy(editNotes = notes) }
    }

    override fun onSaveQuickGradeNow() {
        val current = state.value
        val student = current.editingStudent ?: return
        if (!current.isQuickSaveEnabled()) return

        val entry = DirectGradeEntryParam(
            studentId = student.studentId,
            score = if (current.editAbsent) null else current.editScoreText.trim().toDoubleOrNull(),
            absent = current.editAbsent,
            notes = current.editNotes.trim().ifEmpty { null }
        )

        submitDirectGrades(
            entries = listOf(entry),
            clearPendingIds = setOf(student.studentId),
            closeEditSheet = true
        )
    }

    override fun onStageQuickGradeToBatch() {
        val current = state.value
        val student = current.editingStudent ?: return
        val error = current.editScoreValidationError()
        val edit = PendingDirectGradeEdit(
            studentId = student.studentId,
            scoreText = current.editScoreText.trim(),
            absent = current.editAbsent,
            notes = current.editNotes.trim(),
            validationError = error
        )
        if (error != null) return
        updateState {
            it.copy(
                pendingDirectGrades = it.pendingDirectGrades + (student.studentId to edit),
                editingStudent = null
            )
        }
    }

    override fun onDeleteDirectGrade() {
        val current = state.value
        val student = current.editingStudent ?: return
        if (current.isDeletingDirectGrade || student.entrySource != AttemptEntrySource.DIRECT_GRADE) return

        updateState { it.copy(isDeletingDirectGrade = true) }
        launch(
            block = {
                examRepository.deleteDirectGrade(examId, student.studentId)
                updateState {
                    it.copy(
                        isDeletingDirectGrade = false,
                        editingStudent = null,
                        pendingDirectGrades = it.pendingDirectGrades - student.studentId
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.direct_grade_deleted_successfully),
                    isSuccess = true
                )
                refreshAll()
            },
            onException = { throwable ->
                updateState { it.copy(isDeletingDirectGrade = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_direct_grade),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onSaveBatchDirectGrades() {
        val current = state.value
        if (current.isSavingDirectGrades || current.pendingDirectGrades.isEmpty()) return
        if (current.hasInvalidPendingBatchGrades()) return

        val maxScore = current.maxScore()
        val entries = current.pendingDirectGrades.values.mapNotNull { edit ->
            val err = DirectGradeValidator.validateScoreInput(edit.scoreText, edit.absent, maxScore)
            if (err != null) return@mapNotNull null
            DirectGradeEntryParam(
                studentId = edit.studentId,
                score = if (edit.absent) null else edit.scoreText.toDoubleOrNull(),
                absent = edit.absent,
                notes = edit.notes.ifEmpty { null }
            )
        }
        if (entries.isEmpty()) return

        submitDirectGrades(
            entries = entries,
            clearPendingIds = current.pendingDirectGrades.keys,
            closeEditSheet = false
        )
    }

    override fun onDiscardBatchDirectGrades() {
        updateState { it.copy(pendingDirectGrades = emptyMap()) }
    }

    private fun submitDirectGrades(
        entries: List<DirectGradeEntryParam>,
        clearPendingIds: Set<String>,
        closeEditSheet: Boolean
    ) {
        updateState { it.copy(isSavingDirectGrades = true) }
        launch(
            block = {
                val result = examRepository.saveDirectGrades(examId, entries)
                updateState {
                    it.copy(
                        isSavingDirectGrades = false,
                        editingStudent = if (closeEditSheet) null else it.editingStudent,
                        pendingDirectGrades = it.pendingDirectGrades - clearPendingIds
                    )
                }
                showSnackBar(
                    title = UiText.DynamicString(
                        getString(Res.string.direct_grades_saved_successfully, result.savedCount)
                    ),
                    isSuccess = true
                )
                refreshAll()
            },
            onException = { throwable ->
                updateState { it.copy(isSavingDirectGrades = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_direct_grades),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onSelectSubmissionFilter(filter: AdminSubmissionFilterStatus) {
        if (state.value.selectedSubmissionFilter == filter) return
        updateState { it.copy(selectedSubmissionFilter = filter) }
        submissionsPaginator.reset()
    }

    override fun onLoadMoreSubmissions() {
        submissionsPaginator.loadNextItems()
    }

    override fun onRetrySubmissions() {
        submissionsPaginator.reset()
    }

    override fun onClickSubmission(submission: AdminSubmissionSummary) {
        navigate(
            AdminGradeSubmissionRoute(
                examId = examId,
                attemptId = submission.attemptId,
                studentName = submission.studentName
            )
        )
    }

    companion object {
        const val DIRECT_GRADES_IMPORTED = "DIRECT_GRADES_IMPORTED"
        private const val PAGE_SIZE = 20
        private const val YEARS_PAGE_SIZE = 100
        private const val SEARCH_DEBOUNCE_MS = 350L
    }
}
