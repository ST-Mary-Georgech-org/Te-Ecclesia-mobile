package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.QuestionTopic
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuestionTopicDto(
    @SerialName("id")
    val id: Long,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("name")
    val name: String,
    @SerialName("lessons")
    val lessons: List<QuestionTopicLessonDto> = emptyList()
)

fun QuestionTopicDto.toDomain() = QuestionTopic(
    id = id,
    levelId = levelId,
    name = name,
    lessons = lessons.map { it.toDomain() }
)
