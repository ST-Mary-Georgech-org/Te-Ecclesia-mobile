package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminSubmissionSummary(
    val attemptId: String,
    val studentId: String,
    val studentName: String,
    val studentImageUrl: String?,
    val submittedAt: LocalDateTime,
    val gradingStatus: SubmissionGradingStatus,
    val autoGradedScore: Double,
    val manualGradedScore: Double?,
    val totalScore: Double?,
    val maxPossibleScore: Double,
    val pendingManualQuestionsCount: Int,
    val appFlavor: AppFlavor,
    val submissionReason: ExamSubmissionReason,
    val examResourceUrl: String?,
    val resourceLinkOpenedAt: LocalDateTime?,
    val resourceLinkCopiedAt: LocalDateTime?
)
