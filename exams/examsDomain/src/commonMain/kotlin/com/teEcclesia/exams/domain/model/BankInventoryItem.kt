package com.teEcclesia.exams.domain.model

data class BankInventoryItem(
    val topicId: Long?,
    val lessonId: Long?,
    val questionType: QuestionType,
    val difficulty: QuestionDifficulty,
    val count: Int
)
