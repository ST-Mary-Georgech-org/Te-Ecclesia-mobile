package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminExamDetail
import com.teEcclesia.exams.domain.model.AdminExamStatus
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
    @SerialName("shuffleQuestions")
    val shuffleQuestions: Boolean,
    @SerialName("targetYearIds")
    val targetYearIds: List<Long>,
    @SerialName("startAt")
    val startAt: String,
    @SerialName("endAt")
    val endAt: String,
    @SerialName("status")
    val status: AdminExamStatus,
    @SerialName("blueprintRules")
    val blueprintRules: List<AdminBlueprintRuleDto>,
    @SerialName("pinnedQuestions")
    val pinnedQuestions: List<AdminPinnedQuestionDto>,
    @SerialName("blockedUsers")
    val blockedUsers: List<AdminBlockedUserDto> = emptyList(),
    @SerialName("minAttendancePercentage")
    val minAttendancePercentage: Int? = null,
    @SerialName("attendanceEvents")
    val attendanceEvents: List<AdminExamAttendanceEventDto> = emptyList()
)

fun AdminExamDetailDto.toDomain() = AdminExamDetail(
    id = id,
    title = title,
    description = description?.ifEmpty { null },
    levelId = levelId,
    defaultTopicId = defaultTopicId,
    defaultTopicName = defaultTopicName?.ifEmpty { null },
    totalScore = totalScore,
    shuffleQuestions = shuffleQuestions,
    targetYearIds = targetYearIds,
    startAt = startAt.toLocalDateTimeOrDefault(),
    endAt = endAt.toLocalDateTimeOrDefault(),
    status = status,
    blueprintRules = blueprintRules.map { it.toDomain() },
    pinnedQuestions = pinnedQuestions.map { it.toDomain() },
    blockedUsers = blockedUsers.map { it.toDomain() },
    minAttendancePercentage = minAttendancePercentage,
    attendanceEvents = attendanceEvents.map { it.toDomain() }
)
