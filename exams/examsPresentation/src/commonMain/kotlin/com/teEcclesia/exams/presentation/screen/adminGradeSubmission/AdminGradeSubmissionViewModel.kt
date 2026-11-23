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
import com.teEcclesia.shared.domain.model.toSafeByteArray
import kotlinx.coroutines.Job
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_file
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.failed_to_save_grading
import teecclesia.designsystem.generated.resources.grading_saved_successfully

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
            val isManualOrPending = !answer.isAutoGraded ||
                answer.gradingStatus == AnswerGradingStatus.PENDING_MANUAL_REVIEW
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
        popBackStack()
    }

    override fun onReload() {
        loadDetail()
    }

    override fun onToggleFilterNeedsReview(enabled: Boolean) {
        updateState { it.copy(filterNeedsReviewOnly = enabled) }
    }

    override fun onEnableOverride(answerId: Long) {
        updateDraft(answerId) { it.copy(isEditingOverride = true) }
    }

    override fun onEarnedPointsChange(answerId: Long, text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateDraft(answerId) { it.copy(earnedPointsText = filtered) }
        }
    }

    override fun onQuickScore(answerId: Long, points: Double) {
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
        if (!current.isSaveEnabled()) return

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

    private companion object {
        val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif")
    }
}
