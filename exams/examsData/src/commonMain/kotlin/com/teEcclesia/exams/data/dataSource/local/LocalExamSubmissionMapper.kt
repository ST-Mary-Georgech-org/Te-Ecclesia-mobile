package com.teEcclesia.exams.data.dataSource.local

import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.LocalExamAnswer
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SubmitAnswerParam
import com.teEcclesia.exams.domain.model.SubmitBlankAnswerParam
import com.teEcclesia.exams.domain.model.SubmitExamParam
import com.teEcclesia.exams.domain.model.SubmitMatchedPairParam
import com.teEcclesia.exams.domain.model.TakeExamQuestion

fun LocalExamDraft.toSubmitExamParam(
    answersByQuestionId: Map<Long, LocalExamAnswer>
): SubmitExamParam {
    val answerParams = exam.questions.mapNotNull { question ->
        val answer = answersByQuestionId[question.id] ?: return@mapNotNull null
        question.toSubmitAnswerParam(answer)
    }
    return SubmitExamParam(
        answers = answerParams,
        submissionReason = pendingSubmissionReason ?: ExamSubmissionReason.NORMAL,
        submittedAt = pendingSubmittedAt,
        resourceLinkOpenedAt = resourceLinkOpenedAt,
        resourceLinkCopiedAt = resourceLinkCopiedAt
    )
}

private fun TakeExamQuestion.toSubmitAnswerParam(answer: LocalExamAnswer): SubmitAnswerParam? {
    val base = emptySubmitAnswerParam(id)
    return when (questionType) {
        QuestionType.MULTIPLE_CHOICE_SINGLE,
        QuestionType.MULTIPLE_CHOICE_MULTI -> {
            answer.selectedOptionIds
                .takeIf { it.isNotEmpty() }
                ?.let { base.copy(selectedOptionIds = it) }
        }

        QuestionType.TRUE_FALSE -> {
            answer.selectedBoolean?.let { base.copy(selectedBoolean = it) }
        }

        QuestionType.MATCHING -> {
            answer.matchedPairs
                .takeIf { it.isNotEmpty() }
                ?.entries
                ?.map { SubmitMatchedPairParam(leftOptionId = it.key, rightMatchKey = it.value) }
                ?.let { base.copy(matchedPairs = it) }
        }

        QuestionType.ORDERING -> {
            answer.orderedOptionIds
                .takeIf { it.isNotEmpty() }
                ?.let { base.copy(orderedOptionIds = it) }
        }

        QuestionType.SHORT_ANSWER,
        QuestionType.ESSAY -> {
            answer.text.trim()
                .takeIf { it.isNotEmpty() }
                ?.let { base.copy(answerText = it) }
        }

        QuestionType.FILL_IN_THE_BLANK -> {
            answer.blankAnswers
                .filterValues { it.isNotBlank() }
                .entries
                .sortedBy { it.key }
                .map { SubmitBlankAnswerParam(blankIndex = it.key, text = it.value.trim()) }
                .takeIf { it.isNotEmpty() }
                ?.let { base.copy(blankAnswers = it) }
        }

        QuestionType.FILE_UPLOAD,
        QuestionType.AUDIO_RECORDING -> {
            val path = answer.uploadedFileRelativePath?.takeIf { it.isNotBlank() } ?: return null
            base.copy(
                fileUrl = path,
                fileName = answer.uploadedFileName,
                fileMimeType = answer.uploadedFileMimeType,
                fileSizeBytes = answer.uploadedFileSizeBytes,
                audioDurationSeconds = answer.audioDurationSeconds
            )
        }
    }
}

private fun emptySubmitAnswerParam(questionId: Long) = SubmitAnswerParam(
    questionId = questionId,
    answerText = null,
    selectedBoolean = null,
    selectedOptionIds = null,
    matchedPairs = null,
    orderedOptionIds = null,
    blankAnswers = null,
    fileUrl = null,
    fileName = null,
    fileMimeType = null,
    fileSizeBytes = null,
    audioDurationSeconds = null
)
