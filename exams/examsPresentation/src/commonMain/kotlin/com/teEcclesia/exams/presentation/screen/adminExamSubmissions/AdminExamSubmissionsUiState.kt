package com.teEcclesia.exams.presentation.screen.adminExamSubmissions

import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary

data class AdminExamSubmissionsUiState(
    val examId: Long = 0L,
    val examTitle: String = "",
    val selectedFilter: AdminSubmissionFilterStatus = AdminSubmissionFilterStatus.ALL,
    val totalScore: Double = 0.0,
    val totalSubmissions: Long = 0L,
    val pendingReviewCount: Long = 0L,
    val gradedCount: Long = 0L,
    val archivedCount: Long = 0L,
    val submissions: List<AdminSubmissionSummary> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)
