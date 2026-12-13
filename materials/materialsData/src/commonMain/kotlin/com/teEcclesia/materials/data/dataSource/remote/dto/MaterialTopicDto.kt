package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialTopicDto(
    @SerialName("id") val id: Long,
    @SerialName("levelId") val levelId: Long,
    @SerialName("name") val name: String,
    @SerialName("lessons") val lessons: List<MaterialTopicLessonDto>
)

@Serializable
data class MaterialTopicLessonDto(
    @SerialName("id") val id: Long,
    @SerialName("topicId") val topicId: Long,
    @SerialName("lessonNumber") val lessonNumber: Int,
    @SerialName("title") val title: String?
)

fun MaterialTopicDto.toDomain(): QuestionTopic = QuestionTopic(
    id = id,
    levelId = levelId,
    name = name,
    lessons = lessons.map { it.toDomain() }
)

fun MaterialTopicLessonDto.toDomain(): QuestionTopicLesson = QuestionTopicLesson(
    id = id,
    topicId = topicId,
    lessonNumber = lessonNumber,
    title = title?.ifEmpty { null }
)
