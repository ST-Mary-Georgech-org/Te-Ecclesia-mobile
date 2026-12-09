package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class ExamInsights(
    val examId: Long,
    val examTitle: String,
    val examType: ExamType,
    val levelName: String,
    val totalScore: Double,
    val passingScore: Double,
    val usingDefaultPassingScore: Boolean,
    val resultsPublished: Boolean,
    val resultsPublishedAt: LocalDateTime?,
    val resultVisibilityMode: ResultVisibilityMode,
    val showCorrectAnswers: Boolean,
    val eligibleCount: Int,
    val submittedOnlineCount: Int,
    val directGradedCount: Int,
    val gradedCount: Int,
    val pendingReviewCount: Int,
    val inProgressCount: Int,
    val absentCount: Int,
    val notSubmittedCount: Int,
    val archivedCount: Int,
    val averageScore: Double?,
    val averagePercentage: Double?,
    val medianScore: Double?,
    val highestScore: Double?,
    val lowestScore: Double?,
    val passedCount: Int,
    val failedCount: Int,
    val passRatePercentage: Double?,
    val scoreDistribution: List<ScoreDistributionBucket>
)
