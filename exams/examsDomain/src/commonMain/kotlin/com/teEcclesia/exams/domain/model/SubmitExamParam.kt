package com.teEcclesia.exams.domain.model

data class SubmitExamParam(
    val answers: List<SubmitAnswerParam>,
    val submissionReason: ExamSubmissionReason
)

