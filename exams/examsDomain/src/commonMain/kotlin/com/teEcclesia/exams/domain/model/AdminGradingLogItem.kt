package com.teEcclesia.exams.domain.model

data class AdminGradingLogItem(
    val id: Long,
    val answerId: Long,
    val questionOrder: Int,
    val previousPoints: Double?,
    val newPoints: Double?,
    val previousFeedback: String?,
    val newFeedback: String?
)
