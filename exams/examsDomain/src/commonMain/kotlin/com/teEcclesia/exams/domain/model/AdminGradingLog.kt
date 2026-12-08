package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminGradingLog(
    val id: Long,
    val actionType: GradingActionType,
    val actorName: String?,
    val previousMaxScore: Double?,
    val newMaxScore: Double?,
    val previousTotalScore: Double?,
    val newTotalScore: Double?,
    val createdAt: LocalDateTime,
    val items: List<AdminGradingLogItem>
)
