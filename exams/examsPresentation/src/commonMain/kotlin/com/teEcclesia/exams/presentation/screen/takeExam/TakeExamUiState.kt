package com.teEcclesia.exams.presentation.screen.takeExam

import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.LocalExamAnswer
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.LocalExamDraftStatus
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.TakeExam
import com.teEcclesia.exams.domain.model.TakeExamQuestion
import com.teEcclesia.exams.presentation.shared.mapper.extractBlankIndices
import com.teEcclesia.shared.domain.model.SafeByteArray
import com.teEcclesia.shared.domain.utils.getNow
import kotlinx.datetime.LocalDateTime

private const val SECONDS_PER_MINUTE = 60L
private const val SECONDS_PER_HOUR = 3600L
private const val SECONDS_PER_DAY = 86400L
private const val URGENT_THRESHOLD_SECONDS = 300L

data class TakeExamUiState(
    val examId: Long = 0L,
    val examTitle: String = "",
    val isPreview: Boolean = false,
    val exam: TakeExam? = null,
    val answers: Map<Long, StudentQuestionAnswerState> = emptyMap(),
    val expandedHintQuestionIds: Set<Long> = emptySet(),
    val remainingSeconds: Long? = null,
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isSubmitting: Boolean = false,
    val showConfirmDialog: Boolean = false,
    val showExitConfirmDialog: Boolean = false,
    val leaveCount: Int = 0,
    val killCount: Int = 0,
    val isPickingMedia: Boolean = false,
    val isOpeningResourceUrl: Boolean = false,
    val preserveClipboardOnNextFocus: Boolean = false,
    val resourceLinkOpenedAt: LocalDateTime? = null,
    val resourceLinkCopiedAt: LocalDateTime? = null,
    val zoomImageUrl: String? = null,
    val zoomLocalImageBytes: SafeByteArray? = null,
    val isPdfViewerVisible: Boolean = false,
    val pdfBytes: SafeByteArray? = null,
    val isLoadingPdf: Boolean = false,
    val isPdfError: Boolean = false,
    val activePdfUrl: String? = null,
    val isCameraSupported: Boolean = false,
    val isKidsVersion: Boolean = false,
    val isCopticKeyboardEnabled: Boolean = false,
    val activeCopticTarget: TakeExamCopticTarget? = null
)

fun TakeExamUiState.hasWritingQuestions(): Boolean {
    return exam?.questions.orEmpty().any { question ->
        question.questionType == QuestionType.SHORT_ANSWER ||
            question.questionType == QuestionType.FILL_IN_THE_BLANK ||
            question.questionType == QuestionType.ESSAY
    }
}

fun TakeExamUiState.questionBlanks(question: TakeExamQuestion): List<Int> {
    val parsed = extractBlankIndices(question.questionText)
    return if (parsed.isNotEmpty()) {
        parsed
    } else if (question.blankCount > 0) {
        (1..question.blankCount).toList()
    } else {
        emptyList()
    }
}

fun TakeExamUiState.isQuestionAnswered(question: TakeExamQuestion): Boolean {
    val ans = answers[question.id] ?: return false
    return when (question.questionType) {
        QuestionType.MULTIPLE_CHOICE_SINGLE -> ans.selectedOptionIds.size == 1
        QuestionType.MULTIPLE_CHOICE_MULTI -> ans.selectedOptionIds.isNotEmpty()
        QuestionType.TRUE_FALSE -> ans.selectedBoolean != null
        QuestionType.MATCHING -> {
            question.matchingLeftItems.isNotEmpty() &&
                ans.matchedPairs.size == question.matchingLeftItems.size
        }

        QuestionType.ORDERING -> {
            question.options.isNotEmpty() &&
                ans.orderedOptionIds.size == question.options.size
        }

        QuestionType.SHORT_ANSWER,
        QuestionType.ESSAY -> ans.text.isNotBlank()

        QuestionType.FILL_IN_THE_BLANK -> {
            val blanks = questionBlanks(question)
            blanks.isNotEmpty() && blanks.all { idx ->
                ans.blankAnswers[idx]?.isNotBlank() == true
            }
        }

        QuestionType.FILE_UPLOAD -> {
            (!ans.uploadedFileRelativePath.isNullOrBlank() || ans.pendingMedia != null) && !ans.isUploading
        }

        QuestionType.AUDIO_RECORDING -> {
            !isKidsVersion &&
                (!ans.uploadedFileRelativePath.isNullOrBlank() || ans.pendingMedia != null) &&
                !ans.isUploading
        }
    }
}

fun TakeExamUiState.answeredCount(): Int {
    return exam?.questions.orEmpty().count { isQuestionAnswered(it) }
}

fun TakeExamUiState.isGuardActive(): Boolean {
    return !isPreview && !isLoading && exam != null && !isSubmitting
}

fun TakeExamUiState.isSubmitEnabled(): Boolean {
    val currentExam = exam ?: return false
    if (currentExam.questions.isEmpty() || isSubmitting) return false
    if (answers.values.any { it.isUploading }) return false
    return currentExam.questions.all { isQuestionAnswered(it) }
}

fun TakeExamUiState.isTimeUrgent(): Boolean {
    val seconds = remainingSeconds ?: return false
    return seconds <= URGENT_THRESHOLD_SECONDS
}

fun TakeExamUiState.remainingDays(): Long {
    val totalSeconds = remainingSeconds ?: return 0L
    return totalSeconds / SECONDS_PER_DAY
}

fun TakeExamUiState.formatRemainingClock(): String {
    val totalSeconds = remainingSeconds ?: return ""
    val hours = (totalSeconds % SECONDS_PER_DAY) / SECONDS_PER_HOUR
    val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}

fun TakeExamUiState.toLocalDraft(
    exam: TakeExam,
    isSessionActive: Boolean,
    status: LocalExamDraftStatus,
    pendingSubmissionReason: ExamSubmissionReason?,
    pendingSubmittedAt: LocalDateTime?
): LocalExamDraft {
    val localAnswers = answers.mapValues { (questionId, ans) ->
        LocalExamAnswer(
            questionId = questionId,
            text = ans.text,
            selectedBoolean = ans.selectedBoolean,
            selectedOptionIds = ans.selectedOptionIds,
            matchedPairs = ans.matchedPairs,
            orderedOptionIds = ans.orderedOptionIds,
            blankAnswers = ans.blankAnswers,
            uploadedFileRelativePath = ans.uploadedFileRelativePath,
            uploadedFileUrl = ans.uploadedFileUrl,
            uploadedFileName = ans.uploadedFileName,
            uploadedFileMimeType = ans.uploadedFileMimeType,
            uploadedFileSizeBytes = ans.uploadedFileSizeBytes,
            audioDurationSeconds = ans.audioDurationSeconds,
            pendingMedia = ans.pendingMedia
        )
    }
    return LocalExamDraft(
        userId = "",
        exam = exam,
        answers = localAnswers,
        backgroundLeaveCount = leaveCount,
        killCount = killCount,
        isSessionActive = isSessionActive,
        status = status,
        pendingSubmissionReason = pendingSubmissionReason,
        pendingSubmittedAt = pendingSubmittedAt,
        resourceLinkOpenedAt = resourceLinkOpenedAt,
        resourceLinkCopiedAt = resourceLinkCopiedAt,
        lastUpdatedAt = getNow()
    )
}

fun LocalExamAnswer.toUiState(): StudentQuestionAnswerState {
    return StudentQuestionAnswerState(
        text = text,
        selectedBoolean = selectedBoolean,
        selectedOptionIds = selectedOptionIds,
        matchedPairs = matchedPairs,
        orderedOptionIds = orderedOptionIds,
        blankAnswers = blankAnswers,
        uploadedFileUrl = uploadedFileUrl,
        uploadedFileRelativePath = uploadedFileRelativePath,
        uploadedFileName = uploadedFileName,
        uploadedFileMimeType = uploadedFileMimeType,
        uploadedFileSizeBytes = uploadedFileSizeBytes,
        audioDurationSeconds = audioDurationSeconds ?: 0,
        pendingMedia = pendingMedia
    )
}
