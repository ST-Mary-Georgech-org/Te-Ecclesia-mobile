package com.teEcclesia.exams.domain.model

data class AdminBlueprintRule(
    val id: Long,
    val topicId: Long?,
    val topicName: String?,
    val lessons: List<QuestionTopicLesson>,
    val questionType: QuestionType?,
    val difficulty: QuestionDifficulty?,
    val questionCount: Int,
    val displayOrder: Int
)
