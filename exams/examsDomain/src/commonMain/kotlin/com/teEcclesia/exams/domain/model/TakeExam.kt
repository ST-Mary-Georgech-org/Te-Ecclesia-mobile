package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class TakeExam(
    val id: Long,
    val attemptId: String,
    val title: String,
    val description: String?,
    val totalScore: Double,
    val showQuestionPoints: Boolean,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val durationMinutes: Int?,
    val startedAt: LocalDateTime?,
    val effectiveEndAt: LocalDateTime,
    val resourceUrl: String?,
    val resourceLabel: String?,
    val questions: List<TakeExamQuestion>
)
