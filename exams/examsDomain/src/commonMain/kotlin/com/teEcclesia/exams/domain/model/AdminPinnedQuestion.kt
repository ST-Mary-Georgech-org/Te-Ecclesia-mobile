package com.teEcclesia.exams.domain.model

data class AdminPinnedQuestion(
    val id: Long,
    val questionId: Long,
    val questionText: String,
    val questionType: QuestionType,
    val difficulty: QuestionDifficulty,
    val basePoints: Double,
    val displayOrder: Int
)
