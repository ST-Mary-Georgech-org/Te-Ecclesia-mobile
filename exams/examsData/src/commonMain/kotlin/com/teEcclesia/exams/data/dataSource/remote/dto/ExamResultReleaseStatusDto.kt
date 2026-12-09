package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamResultReleaseStatus
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExamResultReleaseStatusDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("resultsPublishedAt")
    val resultsPublishedAt: String?,
    @SerialName("resultVisibilityMode")
    val resultVisibilityMode: ResultVisibilityMode,
    @SerialName("showCorrectAnswers")
    val showCorrectAnswers: Boolean,
    @SerialName("pendingReviewCount")
    val pendingReviewCount: Long,
    @SerialName("notifiedStudentsCount")
    val notifiedStudentsCount: Int
)

fun ExamResultReleaseStatusDto.toDomain() = ExamResultReleaseStatus(
    examId = examId,
    resultsPublishedAt = resultsPublishedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    resultVisibilityMode = resultVisibilityMode,
    showCorrectAnswers = showCorrectAnswers,
    pendingReviewCount = pendingReviewCount,
    notifiedStudentsCount = notifiedStudentsCount
)
