package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminGradingLog
import com.teEcclesia.exams.domain.model.GradingActionType
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminGradingLogDto(
    @SerialName("id")
    val id: Long,
    @SerialName("actionType")
    val actionType: String,
    @SerialName("actorName")
    val actorName: String?,
    @SerialName("previousMaxScore")
    val previousMaxScore: Double?,
    @SerialName("newMaxScore")
    val newMaxScore: Double?,
    @SerialName("previousTotalScore")
    val previousTotalScore: Double?,
    @SerialName("newTotalScore")
    val newTotalScore: Double?,
    @SerialName("createdAt")
    val createdAt: String,
    @SerialName("items")
    val items: List<AdminGradingLogItemDto>
)

fun AdminGradingLogDto.toDomain() = AdminGradingLog(
    id = id,
    actionType = GradingActionType.fromStringOrDefault(actionType),
    actorName = actorName?.ifEmpty { null },
    previousMaxScore = previousMaxScore,
    newMaxScore = newMaxScore,
    previousTotalScore = previousTotalScore,
    newTotalScore = newTotalScore,
    createdAt = createdAt.toLocalDateTimeOrDefault(),
    items = items.map { it.toDomain() }
)
