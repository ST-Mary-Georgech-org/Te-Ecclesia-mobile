package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminBankQuestionSummary(
    val id: Long,
    val levelId: Long,
    val topicId: Long?,
    val topicName: String?,
    val lessonId: Long?,
    val lessonNumber: Int?,
    val lessonTitle: String?,
    val questionType: QuestionType,
    val difficulty: QuestionDifficulty,
    val questionText: String,
    val basePoints: Double,
    val isAutoGraded: Boolean,
    val hasImage: Boolean,
    val hasHint: Boolean,
    val version: Int,
    val createdAt: LocalDateTime
)
