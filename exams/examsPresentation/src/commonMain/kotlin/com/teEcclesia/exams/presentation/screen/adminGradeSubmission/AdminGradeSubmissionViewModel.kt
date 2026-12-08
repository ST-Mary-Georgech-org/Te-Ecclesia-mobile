package com.teEcclesia.exams.presentation.screen.adminGradeSubmission

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.AdminSubmissionDetail
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.exams.domain.model.GradeAnswerParam
import com.teEcclesia.exams.domain.model.GradeSubmissionParam
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.screen.adminExamSubmissions.AdminExamSubmissionsViewModel.Companion.SUBMISSION_GRADED
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.shared.domain.model.toSafeByteArray
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_archive_submission
import teecclesia.designsystem.generated.resources.failed_to_load_file
import teecclesia.designsystem.generated.resources.failed_to_load_grading_history
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.failed_to_save_grading
import teecclesia.designsystem.generated.resources.failed_to_unarchive_submission
import teecclesia.designsystem.generated.resources.failed_to_update_max_score
import teecclesia.designsystem.generated.resources.grading_saved_successfully
import teecclesia.designsystem.generated.resources.max_score_updated_successfully
import teecclesia.designsystem.generated.resources.submission_archived_successfully
import teecclesia.designsystem.generated.resources.submission_unarchived_successfully

class AdminGradeSubmissionViewModel(
    private val examId: Long,
    private val attemptId: String,
    studentName: String,
    private val examRepository: ExamRepository
) : BaseViewModel<AdminGradeSubmissionUiState>(
    AdminGradeSubmissionUiState(
        examId = examId,
        attemptId = attemptId,
        studentName = studentName
    )
),
    AdminGradeSubmissionInteractionListener {

    private var downloadPdfJob: Job? = null
    private var hasChanges: Boolean = false

    private val historyPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            examRepository.getSubmissionGradingHistory(
                examId = examId,
                attemptId = attemptId,
                pageQuery = PageQuery(page = page, size = HISTORY_PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    gradingHistory = current.gradingHistory + pagedData.data,
                    isLoadingHistory = false,
                    isLoadingMoreHistory = false,
                    isHistoryError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.gradingHistory.isEmpty()) {
                    current.copy(isLoadingHistory = loading)
                } else {
                    current.copy(isLoadingMoreHistory = loading)
                }
            }
        },
        onError = { throwable ->
            updateState {
                it.copy(
                    isLoadingHistory = false,
                    isLoadingMoreHistory = false,
                    isHistoryError = true
                )
            }
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_load_grading_history),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState {
                it.copy(
                    gradingHistory = emptyList(),
                    isHistoryError = false
                )
            }
        }
    )

    init {
        loadDetail()
    }

    private fun loadDetail() {
        updateState { it.copy(isLoading = true, isError = false) }
        launch(
            block = {
                val detail = examRepository.getSubmissionDetail(examId, attemptId)
                updateState { applyLoadedDetail(it, detail) }
            },
            onException = { throwable ->
                updateState { it.copy(isLoading = false, isError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_submissions),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun applyLoadedDetail(
        current: AdminGradeSubmissionUiState,
        detail: AdminSubmissionDetail
    ): AdminGradeSubmissionUiState {
        val drafts = detail.answers.associate { answer ->
            val isManualOrPending = !detail.isArchived && (
                !answer.isAutoGraded ||
                    answer.gradingStatus == AnswerGradingStatus.PENDING_MANUAL_REVIEW
                )
            answer.answerId to AnswerGradeDraft(
                earnedPointsText = answer.earnedPoints?.formatScore().orEmpty(),
                feedback = answer.graderFeedback.orEmpty(),
                isEditingOverride = isManualOrPending
            )
        }
        return current.copy(
            detail = detail,
            gradeDrafts = drafts,
            isLoading = false,
            isError = false
        )
    }

    override fun onClickBack() {
        if (hasChanges) {
            popBackStack(SUBMISSION_GRADED to true)
        } else {
            popBackStack()
        }
    }

    override fun onReload() {
        loadDetail()
    }

    override fun onToggleFilterNeedsReview(enabled: Boolean) {
        updateState { it.copy(filterNeedsReviewOnly = enabled) }
    }

    override fun onEnableOverride(answerId: Long) {
        if (state.value.detail?.isArchived == true) return
        updateDraft(answerId) { it.copy(isEditingOverride = true) }
    }

    override fun onEarnedPointsChange(answerId: Long, text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateDraft(answerId) { it.copy(earnedPointsText = filtered) }
        }
    }

    override fun onQuickScore(answerId: Long, points: Double) {
        if (state.value.detail?.isArchived == true) return
        updateDraft(answerId) {
            it.copy(
                earnedPointsText = points.formatScore(),
                isEditingOverride = true
            )
        }
    }

    override fun onFeedbackChange(answerId: Long, text: String) {
        updateDraft(answerId) { it.copy(feedback = text) }
    }

    private fun updateDraft(
        answerId: Long,
        transform: (AnswerGradeDraft) -> AnswerGradeDraft
    ) {
        updateState { current ->
            val existing = current.gradeDrafts[answerId] ?: AnswerGradeDraft(
                earnedPointsText = "",
                feedback = "",
                isEditingOverride = true
            )
            val updated = current.gradeDrafts.toMutableMap()
            updated[answerId] = transform(existing)
            current.copy(gradeDrafts = updated)
        }
    }

    override fun onClickZoomImage(url: String) {
        updateState { it.copy(zoomImageUrl = url) }
    }

    override fun onDismissZoomImage() {
        updateState { it.copy(zoomImageUrl = null) }
    }

    override fun onClickOpenFile(url: String, mimeType: String?) {
        val isImage = mimeType?.startsWith("image/", ignoreCase = true) == true ||
            url.substringBefore('?').substringAfterLast('.', "").lowercase() in IMAGE_EXTENSIONS
        if (isImage) {
            updateState { it.copy(zoomImageUrl = url) }
        } else {
            downloadPdf(url)
        }
    }

    private fun downloadPdf(url: String) {
        downloadPdfJob?.cancel()
        updateState {
            it.copy(
                isPdfViewerVisible = true,
                activePdfUrl = url,
                pdfBytes = null,
                isLoadingPdf = true,
                isPdfError = false
            )
        }
        downloadPdfJob = launch(
            block = {
                val bytes = examRepository.downloadFileBytes(url)
                updateState {
                    it.copy(
                        pdfBytes = bytes.toSafeByteArray(),
                        isLoadingPdf = false,
                        isPdfError = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoadingPdf = false, isPdfError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_file),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissPdfViewer() {
        downloadPdfJob?.cancel()
        downloadPdfJob = null
        updateState {
            it.copy(
                isPdfViewerVisible = false,
                pdfBytes = null,
                isLoadingPdf = false,
                isPdfError = false,
                activePdfUrl = null
            )
        }
    }

    override fun onRetryLoadPdf() {
        val url = state.value.activePdfUrl ?: return
        downloadPdf(url)
    }

    override fun onAudioPlaybackError(throwable: Throwable) {
        showSnackBar(
            title = UiText.StringRes(Res.string.failed_to_load_file),
            message = getLocalizedErrorMessage(throwable),
            isSuccess = false
        )
    }

    override fun onClickSaveGrading() {
        val current = state.value
        val detail = current.detail ?: return
        if (detail.isArchived || !current.isSaveEnabled()) return

        val grades = detail.answers.mapNotNull { answer ->
            val draft = current.gradeDrafts[answer.answerId] ?: return@mapNotNull null
            if (!draft.isEditingOverride) return@mapNotNull null
            val points = draft.earnedPointsText.toDoubleOrNull()?.takeIf { it in 0.0..answer.maxPoints }
                ?: return@mapNotNull null
            GradeAnswerParam(
                answerId = answer.answerId,
                earnedPoints = points,
                feedback = draft.feedback.trim().ifEmpty { null }
            )
        }
        if (grades.isEmpty()) return

        updateState { it.copy(isSaving = true) }
        launch(
            block = {
                examRepository.gradeSubmission(
                    examId = examId,
                    attemptId = attemptId,
                    param = GradeSubmissionParam(grades = grades)
                )
                snackBarManager.showSnackBar(
                    title = UiText.StringRes(Res.string.grading_saved_successfully),
                    isSuccess = true
                )
                popBackStack(SUBMISSION_GRADED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isSaving = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_grading),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickArchiveToggle() {
        if (state.value.detail == null || state.value.isArchiving) return
        updateState { it.copy(showArchiveConfirmDialog = true) }
    }

    override fun onDismissArchiveConfirmDialog() {
        updateState { it.copy(showArchiveConfirmDialog = false) }
    }

    override fun onConfirmArchiveToggle() {
        val detail = state.value.detail ?: return
        val willArchive = !detail.isArchived
        updateState { it.copy(showArchiveConfirmDialog = false, isArchiving = true) }
        launch(
            block = {
                val updated = if (willArchive) {
                    examRepository.archiveSubmission(examId, attemptId)
                } else {
                    examRepository.unarchiveSubmission(examId, attemptId)
                }
                hasChanges = true
                updateState { applyLoadedDetail(it.copy(isArchiving = false), updated) }
                showSnackBar(
                    title = UiText.StringRes(
                        if (willArchive) {
                            Res.string.submission_archived_successfully
                        } else {
                            Res.string.submission_unarchived_successfully
                        }
                    ),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isArchiving = false) }
                showSnackBar(
                    title = UiText.StringRes(
                        if (willArchive) {
                            Res.string.failed_to_archive_submission
                        } else {
                            Res.string.failed_to_unarchive_submission
                        }
                    ),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickEditMaxScore() {
        val detail = state.value.detail ?: return
        if (detail.isArchived) return
        updateState {
            it.copy(
                showEditMaxScoreDialog = true,
                editMaxScoreText = detail.maxPossibleScore.formatScore()
            )
        }
    }

    override fun onEditMaxScoreTextChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateState { it.copy(editMaxScoreText = filtered) }
        }
    }

    override fun onDismissEditMaxScoreDialog() {
        if (state.value.isUpdatingMaxScore) return
        updateState { it.copy(showEditMaxScoreDialog = false) }
    }

    override fun onConfirmEditMaxScore() {
        val current = state.value
        val detail = current.detail ?: return
        if (detail.isArchived || !current.isEditMaxScoreConfirmEnabled()) return
        val newMaxScore = current.editMaxScoreText.toDoubleOrNull()?.takeIf { it >= 0.01 } ?: return

        updateState { it.copy(isUpdatingMaxScore = true) }
        launch(
            block = {
                val updated = examRepository.updateAttemptMaxScore(
                    examId = examId,
                    attemptId = attemptId,
                    maxPossibleScore = newMaxScore
                )
                hasChanges = true
                updateState {
                    applyLoadedDetail(
                        it.copy(
                            isUpdatingMaxScore = false,
                            showEditMaxScoreDialog = false
                        ),
                        updated
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.max_score_updated_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isUpdatingMaxScore = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_update_max_score),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickGradingHistory() {
        updateState { it.copy(isGradingHistoryVisible = true) }
        historyPaginator.reset()
    }

    override fun onDismissGradingHistory() {
        updateState { it.copy(isGradingHistoryVisible = false) }
    }

    override fun onRetryGradingHistory() {
        historyPaginator.reset()
    }

    override fun onLoadMoreGradingHistory() {
        historyPaginator.loadNextItems()
    }

    private companion object {
        val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif")
        const val HISTORY_PAGE_SIZE = 20
    }
}
