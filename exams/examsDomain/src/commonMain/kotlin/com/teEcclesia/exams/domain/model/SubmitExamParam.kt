package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class SubmitExamParam(
    val answers: List<SubmitAnswerParam>,
    val submissionReason: ExamSubmissionReason,
    val submittedAt: LocalDateTime?,
    val resourceLinkOpenedAt: LocalDateTime?,
    val resourceLinkCopiedAt: LocalDateTime?
)

