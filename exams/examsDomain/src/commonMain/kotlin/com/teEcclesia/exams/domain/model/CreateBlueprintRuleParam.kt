package com.teEcclesia.exams.domain.model

data class CreateBlueprintRuleParam(
    val topicId: Long?,
    val lessonIds: List<Long>,
    val questionType: QuestionType?,
    val difficulty: QuestionDifficulty?,
    val questionCount: Int,
    val displayOrder: Int
)
