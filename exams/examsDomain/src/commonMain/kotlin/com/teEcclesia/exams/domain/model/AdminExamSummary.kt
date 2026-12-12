package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminExamSummary(
    val id: Long,
    val title: String,
    val description: String?,
    val levelId: Long,
    val defaultTopicId: Long?,
    val defaultTopicName: String?,
    val totalScore: Double,
    val passingScore: Double?,
    val examType: ExamType,
    val shuffleQuestions: Boolean,
    val showQuestionPoints: Boolean,
    val targetYearIds: List<Long>,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val status: AdminExamStatus,
    val resultsPublished: Boolean,
    val resultsPublishedAt: LocalDateTime?,
    val questionCount: Int,
    val submissionCount: Int,
    val pendingReviewCount: Int,
    val durationMinutes: Int?,
    val resourceUrl: String?,
    val resourceLabel: String?
)
