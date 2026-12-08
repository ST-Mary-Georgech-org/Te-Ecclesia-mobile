package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class ExamSubmissionResult(
    val attemptId: String,
    val examId: Long,
    val submittedAt: LocalDateTime
)
