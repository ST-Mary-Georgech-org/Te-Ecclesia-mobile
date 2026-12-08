package com.teEcclesia.exams.domain.model

data class QuestionTopic(
    val id: Long,
    val levelId: Long,
    val name: String,
    val lessons: List<QuestionTopicLesson>
)
