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
    val isArchived: Boolean,
    val archivedAt: LocalDateTime?,
    val archivedByName: String?,
    val submissionReason: ExamSubmissionReason,
    val examResourceUrl: String?,
    val resourceLinkOpenedAt: LocalDateTime?,
    val resourceLinkCopiedAt: LocalDateTime?,
    val answers: List<AdminSubmissionAnswerDetail>
)
