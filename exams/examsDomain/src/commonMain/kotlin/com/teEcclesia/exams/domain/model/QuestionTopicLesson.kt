package com.teEcclesia.exams.domain.model

data class QuestionTopicLesson(
    val id: Long,
    val topicId: Long,
    val lessonNumber: Int,
    val title: String?
)
