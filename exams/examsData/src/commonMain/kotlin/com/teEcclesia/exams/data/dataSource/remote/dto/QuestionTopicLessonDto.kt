package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuestionTopicLessonDto(
    @SerialName("id")
    val id: Long,
    @SerialName("topicId")
    val topicId: Long,
    @SerialName("lessonNumber")
    val lessonNumber: Int,
    @SerialName("title")
    val title: String? = null
)

fun QuestionTopicLessonDto.toDomain() = QuestionTopicLesson(
    id = id,
    topicId = topicId,
    lessonNumber = lessonNumber,
    title = title?.ifEmpty { null }
)
