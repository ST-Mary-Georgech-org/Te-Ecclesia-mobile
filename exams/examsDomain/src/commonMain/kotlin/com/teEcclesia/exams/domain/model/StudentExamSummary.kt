package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class StudentExamSummary(
    val id: Long,
    val title: String,
    val description: String?,
    val totalScore: Double,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val status: StudentExamStatus,
    val questionCount: Int,
    val blockInfo: StudentExamBlockInfo?,
    val examType: ExamType,
    val resultsPublished: Boolean,
    val resultStatus: StudentResultStatus?,
    val earnedScore: Double?,
    val maxPossibleScore: Double?,
    val passingScore: Double?,
    val passed: Boolean?,
    val graderNotes: String?,
    val canViewDetailedReview: Boolean,
    val durationMinutes: Int?,
    val attemptEffectiveEndAt: LocalDateTime?
)
