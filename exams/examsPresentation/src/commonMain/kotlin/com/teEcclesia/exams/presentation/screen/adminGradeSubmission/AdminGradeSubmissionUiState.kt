package com.teEcclesia.exams.presentation.screen.adminGradeSubmission

import com.teEcclesia.exams.domain.model.AdminGradingLog
import com.teEcclesia.exams.domain.model.AdminSubmissionAnswerDetail
import com.teEcclesia.exams.domain.model.AdminSubmissionDetail
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.shared.domain.model.SafeByteArray

data class AdminGradeSubmissionUiState(
    val examId: Long = 0L,
    val attemptId: String = "",
    val studentName: String = "",
    val detail: AdminSubmissionDetail? = null,
    val gradeDrafts: Map<Long, AnswerGradeDraft> = emptyMap(),
    val filterNeedsReviewOnly: Boolean = false,
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isSaving: Boolean = false,
    val showArchiveConfirmDialog: Boolean = false,
    val isArchiving: Boolean = false,
    val showEditMaxScoreDialog: Boolean = false,
    val editMaxScoreText: String = "",
    val isUpdatingMaxScore: Boolean = false,
    val isGradingHistoryVisible: Boolean = false,
    val gradingHistory: List<AdminGradingLog> = emptyList(),
    val isLoadingHistory: Boolean = false,
    val isLoadingMoreHistory: Boolean = false,
    val isHistoryError: Boolean = false,
    val zoomImageUrl: String? = null,
    val isPdfViewerVisible: Boolean = false,
    val pdfBytes: SafeByteArray? = null,
    val isLoadingPdf: Boolean = false,
    val isPdfError: Boolean = false,
    val activePdfUrl: String? = null
)

fun AdminGradeSubmissionUiState.visibleAnswers(): List<AdminSubmissionAnswerDetail> {
    val all = detail?.answers.orEmpty()
    return if (filterNeedsReviewOnly) {
        all.filter { !it.isAutoGraded || it.gradingStatus == AnswerGradingStatus.PENDING_MANUAL_REVIEW }
    } else {
        all
    }
}

fun AdminGradeSubmissionUiState.totalManualCount(): Int {
    return detail?.answers.orEmpty().count { !it.isAutoGraded }
}

fun AdminGradeSubmissionUiState.reviewedManualCount(): Int {
    return detail?.answers.orEmpty().count { answer ->
        if (answer.isAutoGraded) {
            false
        } else {
            val draftScore = gradeDrafts[answer.answerId]?.earnedPointsText?.toDoubleOrNull()
            draftScore != null && draftScore in 0.0..answer.maxPoints
        }
    }
}

fun AdminGradeSubmissionUiState.liveComputedTotalScore(): Double {
    return detail?.answers.orEmpty().sumOf { answer ->
        val draftText = gradeDrafts[answer.answerId]?.earnedPointsText
        val draftValue = draftText?.toDoubleOrNull()?.takeIf { it in 0.0..answer.maxPoints }
        draftValue ?: answer.earnedPoints ?: 0.0
    }
}

fun AdminGradeSubmissionUiState.isScoreOutOfRange(answer: AdminSubmissionAnswerDetail): Boolean {
    val text = gradeDrafts[answer.answerId]?.earnedPointsText.orEmpty()
    if (text.isBlank()) return false
    val value = text.toDoubleOrNull() ?: return true
    return value !in 0.0..answer.maxPoints
}

fun AdminGradeSubmissionUiState.isSaveEnabled(): Boolean {
    val currentDetail = detail ?: return false
    if (currentDetail.isArchived || isLoading || isSaving || isArchiving || isUpdatingMaxScore) return false
    val editableAnswers = currentDetail.answers.filter { answer ->
        gradeDrafts[answer.answerId]?.isEditingOverride == true
    }
    if (editableAnswers.isEmpty()) return false
    val hasInvalidScore = editableAnswers.any { isScoreOutOfRange(it) }
    if (hasInvalidScore) return false
    return editableAnswers.any { answer ->
        val score = gradeDrafts[answer.answerId]?.earnedPointsText?.toDoubleOrNull()
        score != null && score in 0.0..answer.maxPoints
    }
}

fun AdminGradeSubmissionUiState.isEditMaxScoreInvalid(): Boolean {
    if (editMaxScoreText.isBlank()) return false
    val value = editMaxScoreText.toDoubleOrNull() ?: return true
    return value < 0.01
}

fun AdminGradeSubmissionUiState.isEditMaxScoreConfirmEnabled(): Boolean {
    if (isUpdatingMaxScore) return false
    val value = editMaxScoreText.toDoubleOrNull() ?: return false
    return value >= 0.01
}
