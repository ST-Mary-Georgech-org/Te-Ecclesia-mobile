package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.domain.model.StudentResultStatus
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentExamSummaryDto(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("startAt")
    val startAt: String,
    @SerialName("endAt")
    val endAt: String,
    @SerialName("status")
    val status: StudentExamStatus,
    @SerialName("questionCount")
    val questionCount: Int,
    @SerialName("blockInfo")
    val blockInfo: StudentExamBlockInfoDto? = null,
    @SerialName("examType")
    val examType: ExamType,
    @SerialName("resultsPublished")
    val resultsPublished: Boolean,
    @SerialName("resultStatus")
    val resultStatus: StudentResultStatus?,
    @SerialName("earnedScore")
    val earnedScore: Double?,
    @SerialName("maxPossibleScore")
    val maxPossibleScore: Double?,
    @SerialName("passingScore")
    val passingScore: Double?,
    @SerialName("passed")
    val passed: Boolean?,
    @SerialName("graderNotes")
    val graderNotes: String?,
    @SerialName("canViewDetailedReview")
    val canViewDetailedReview: Boolean,
    @SerialName("durationMinutes")
    val durationMinutes: Int? = null,
    @SerialName("attemptEffectiveEndAt")
    val attemptEffectiveEndAt: String? = null
)

fun StudentExamSummaryDto.toDomain() = StudentExamSummary(
    id = id,
    title = title,
    description = description?.ifEmpty { null },
    totalScore = totalScore,
    startAt = startAt.toLocalDateTimeOrDefault(),
    endAt = endAt.toLocalDateTimeOrDefault(),
    status = status,
    questionCount = questionCount,
    blockInfo = blockInfo?.toDomain(),
    examType = examType,
    resultsPublished = resultsPublished,
    resultStatus = resultStatus,
    earnedScore = earnedScore,
    maxPossibleScore = maxPossibleScore,
    passingScore = passingScore,
    passed = passed,
    graderNotes = graderNotes?.ifEmpty { null },
    canViewDetailedReview = canViewDetailedReview,
    durationMinutes = durationMinutes,
    attemptEffectiveEndAt = attemptEffectiveEndAt?.ifEmpty { null }?.toLocalDateTimeOrDefault()
)
