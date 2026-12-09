package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class ExamResultReleaseStatus(
    val examId: Long,
    val resultsPublishedAt: LocalDateTime?,
    val resultVisibilityMode: ResultVisibilityMode,
    val showCorrectAnswers: Boolean,
    val pendingReviewCount: Long,
    val notifiedStudentsCount: Int
)
