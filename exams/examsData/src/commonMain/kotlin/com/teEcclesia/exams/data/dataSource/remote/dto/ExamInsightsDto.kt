package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamInsights
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExamInsightsDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("examTitle")
    val examTitle: String,
    @SerialName("examType")
    val examType: ExamType,
    @SerialName("levelName")
    val levelName: String,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("passingScore")
    val passingScore: Double,
    @SerialName("usingDefaultPassingScore")
    val usingDefaultPassingScore: Boolean,
    @SerialName("resultsPublished")
    val resultsPublished: Boolean,
    @SerialName("resultsPublishedAt")
    val resultsPublishedAt: String?,
    @SerialName("resultVisibilityMode")
    val resultVisibilityMode: ResultVisibilityMode,
    @SerialName("showCorrectAnswers")
    val showCorrectAnswers: Boolean,
    @SerialName("eligibleCount")
    val eligibleCount: Int,
    @SerialName("submittedOnlineCount")
    val submittedOnlineCount: Int,
    @SerialName("directGradedCount")
    val directGradedCount: Int,
    @SerialName("gradedCount")
    val gradedCount: Int,
    @SerialName("pendingReviewCount")
    val pendingReviewCount: Int,
    @SerialName("inProgressCount")
    val inProgressCount: Int,
    @SerialName("absentCount")
    val absentCount: Int,
    @SerialName("notSubmittedCount")
    val notSubmittedCount: Int,
    @SerialName("archivedCount")
    val archivedCount: Int,
    @SerialName("averageScore")
    val averageScore: Double?,
    @SerialName("averagePercentage")
    val averagePercentage: Double?,
    @SerialName("medianScore")
    val medianScore: Double?,
    @SerialName("highestScore")
    val highestScore: Double?,
    @SerialName("lowestScore")
    val lowestScore: Double?,
    @SerialName("passedCount")
    val passedCount: Int,
    @SerialName("failedCount")
    val failedCount: Int,
    @SerialName("passRatePercentage")
    val passRatePercentage: Double?,
    @SerialName("scoreDistribution")
    val scoreDistribution: List<ScoreBucketDto>
)

fun ExamInsightsDto.toDomain() = ExamInsights(
    examId = examId,
    examTitle = examTitle,
    examType = examType,
    levelName = levelName,
    totalScore = totalScore,
    passingScore = passingScore,
    usingDefaultPassingScore = usingDefaultPassingScore,
    resultsPublished = resultsPublished,
    resultsPublishedAt = resultsPublishedAt?.toLocalDateTimeOrDefault(),
    resultVisibilityMode = resultVisibilityMode,
    showCorrectAnswers = showCorrectAnswers,
    eligibleCount = eligibleCount,
    submittedOnlineCount = submittedOnlineCount,
    directGradedCount = directGradedCount,
    gradedCount = gradedCount,
    pendingReviewCount = pendingReviewCount,
    inProgressCount = inProgressCount,
    absentCount = absentCount,
    notSubmittedCount = notSubmittedCount,
    archivedCount = archivedCount,
    averageScore = averageScore,
    averagePercentage = averagePercentage,
    medianScore = medianScore,
    highestScore = highestScore,
    lowestScore = lowestScore,
    passedCount = passedCount,
    failedCount = failedCount,
    passRatePercentage = passRatePercentage,
    scoreDistribution = scoreDistribution.map { it.toDomain() }
)
