package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.CreateExamParam
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.shared.domain.utils.toUtcInstant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateExamRequestDto(
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("defaultTopicId")
    val defaultTopicId: Long?,
    @SerialName("targetYearIds")
    val targetYearIds: List<Long>,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("shuffleQuestions")
    val shuffleQuestions: Boolean,
    @SerialName("showQuestionPoints")
    val showQuestionPoints: Boolean,
    @SerialName("startAt")
    val startAt: String,
    @SerialName("endAt")
    val endAt: String,
    @SerialName("blueprintRules")
    val blueprintRules: List<CreateBlueprintRuleRequestDto>,
    @SerialName("pinnedQuestions")
    val pinnedQuestions: List<CreatePinnedQuestionRequestDto>,
    @SerialName("blockedUserIds")
    val blockedUserIds: List<String>,
    @SerialName("minAttendancePercentage")
    val minAttendancePercentage: Int?,
    @SerialName("attendanceEventIds")
    val attendanceEventIds: List<Long>,
    @SerialName("examType")
    val examType: ExamType,
    @SerialName("passingScore")
    val passingScore: Double?,
    @SerialName("durationMinutes")
    val durationMinutes: Int?,
    @SerialName("resourceUrl")
    val resourceUrl: String?,
    @SerialName("resourceLabel")
    val resourceLabel: String?
)

fun CreateExamParam.toDto() = CreateExamRequestDto(
    levelId = levelId,
    defaultTopicId = defaultTopicId,
    targetYearIds = targetYearIds,
    title = title,
    description = description?.ifEmpty { null },
    totalScore = totalScore,
    shuffleQuestions = shuffleQuestions,
    showQuestionPoints = showQuestionPoints,
    startAt = startAt.toUtcInstant().toString(),
    endAt = endAt.toUtcInstant().toString(),
    blueprintRules = blueprintRules.map { it.toDto() },
    pinnedQuestions = pinnedQuestions.map { it.toDto() },
    blockedUserIds = blockedUserIds,
    minAttendancePercentage = minAttendancePercentage,
    attendanceEventIds = attendanceEventIds,
    examType = examType,
    passingScore = passingScore,
    durationMinutes = durationMinutes,
    resourceUrl = resourceUrl?.ifEmpty { null },
    resourceLabel = resourceLabel?.ifEmpty { null }
)
