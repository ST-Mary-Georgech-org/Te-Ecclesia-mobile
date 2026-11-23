package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminSubmissionDetail(
    val attemptId: String,
    val examId: Long,
    val examTitle: String,
    val studentId: String,
    val studentName: String,
    val studentImageUrl: String?,
    val appFlavor: AppFlavor,
    val submittedAt: LocalDateTime,
    val gradingStatus: SubmissionGradingStatus,
    val autoGradedScore: Double,
    val manualGradedScore: Double?,
    val totalScore: Double?,
    val maxPossibleScore: Double,
    val gradedByName: String?,
    val gradedAt: LocalDateTime?,
    val answers: List<AdminSubmissionAnswerDetail>
)
