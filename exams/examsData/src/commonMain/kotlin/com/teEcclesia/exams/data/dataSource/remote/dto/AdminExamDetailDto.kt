package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminExamDetail
import com.teEcclesia.exams.domain.model.AdminExamStatus
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminExamDetailDto(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("defaultTopicId")
    val defaultTopicId: Long?,
    @SerialName("defaultTopicName")
    val defaultTopicName: String?,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("passingScore")
    val passingScore: Double?,
    @SerialName("examType")
    val examType: ExamType,
    @SerialName("shuffleQuestions")
    val shuffleQuestions: Boolean,
    @SerialName("showQuestionPoints")
    val showQuestionPoints: Boolean = false,
    @SerialName("targetYearIds")
    val targetYearIds: List<Long>,
    @SerialName("startAt")
    val startAt: String,
    @SerialName("endAt")
    val endAt: String,
    @SerialName("status")
    val status: AdminExamStatus,
    @SerialName("resultsPublished")
    val resultsPublished: Boolean,
    @SerialName("resultsPublishedAt")
    val resultsPublishedAt: String?,
    @SerialName("resultVisibilityMode")
    val resultVisibilityMode: ResultVisibilityMode,
    @SerialName("showCorrectAnswers")
    val showCorrectAnswers: Boolean,
    @SerialName("blueprintRules")
    val blueprintRules: List<AdminBlueprintRuleDto>,
    @SerialName("pinnedQuestions")
    val pinnedQuestions: List<AdminPinnedQuestionDto>,
    @SerialName("blockedUsers")
    val blockedUsers: List<AdminBlockedUserDto> = emptyList(),
    @SerialName("minAttendancePercentage")
    val minAttendancePercentage: Int? = null,
    @SerialName("attendanceEvents")
    val attendanceEvents: List<AdminExamAttendanceEventDto> = emptyList(),
    @SerialName("durationMinutes")
    val durationMinutes: Int? = null,
    @SerialName("resourceUrl")
    val resourceUrl: String? = null,
    @SerialName("resourceLabel")
    val resourceLabel: String? = null
)

fun AdminExamDetailDto.toDomain() = AdminExamDetail(
    id = id,
    title = title,
    description = description?.ifEmpty { null },
    levelId = levelId,
    defaultTopicId = defaultTopicId,
    defaultTopicName = defaultTopicName?.ifEmpty { null },
    totalScore = totalScore,
    passingScore = passingScore,
    examType = examType,
    shuffleQuestions = shuffleQuestions,
    showQuestionPoints = showQuestionPoints,
    targetYearIds = targetYearIds,
    startAt = startAt.toLocalDateTimeOrDefault(),
    endAt = endAt.toLocalDateTimeOrDefault(),
    status = status,
    resultsPublished = resultsPublished,
    resultsPublishedAt = resultsPublishedAt?.toLocalDateTimeOrDefault(),
    resultVisibilityMode = resultVisibilityMode,
    showCorrectAnswers = showCorrectAnswers,
    blueprintRules = blueprintRules.map { it.toDomain() },
    pinnedQuestions = pinnedQuestions.map { it.toDomain() },
    blockedUsers = blockedUsers.map { it.toDomain() },
    minAttendancePercentage = minAttendancePercentage,
    attendanceEvents = attendanceEvents.map { it.toDomain() },
    durationMinutes = durationMinutes,
    resourceUrl = resourceUrl?.ifEmpty { null },
    resourceLabel = resourceLabel?.ifEmpty { null }
)
