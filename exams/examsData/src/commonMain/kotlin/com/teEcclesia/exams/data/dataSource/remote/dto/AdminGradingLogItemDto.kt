package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminGradingLogItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminGradingLogItemDto(
    @SerialName("id")
    val id: Long,
    @SerialName("answerId")
    val answerId: Long,
    @SerialName("questionOrder")
    val questionOrder: Int,
    @SerialName("previousPoints")
    val previousPoints: Double?,
    @SerialName("newPoints")
    val newPoints: Double?,
    @SerialName("previousFeedback")
    val previousFeedback: String?,
    @SerialName("newFeedback")
    val newFeedback: String?
)

fun AdminGradingLogItemDto.toDomain() = AdminGradingLogItem(
    id = id,
    answerId = answerId,
    questionOrder = questionOrder,
    previousPoints = previousPoints,
    newPoints = newPoints,
    previousFeedback = previousFeedback?.ifEmpty { null },
    newFeedback = newFeedback?.ifEmpty { null }
)
