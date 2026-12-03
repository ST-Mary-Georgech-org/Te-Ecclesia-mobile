package com.teEcclesia.exams.domain.model

import com.teEcclesia.shared.domain.utils.PagedData

data class AdminExamSubmissionsPage(
    val examId: Long,
    val examTitle: String,
    val totalScore: Double,
    val totalSubmissions: Long,
    val pendingReviewCount: Long,
    val gradedCount: Long,
    val archivedCount: Long,
    val submissions: PagedData<AdminSubmissionSummary>
)
