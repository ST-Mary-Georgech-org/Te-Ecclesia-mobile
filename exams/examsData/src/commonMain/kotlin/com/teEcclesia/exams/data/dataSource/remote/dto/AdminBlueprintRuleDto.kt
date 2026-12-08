package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminBlueprintRule
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBlueprintRuleDto(
    @SerialName("id")
    val id: Long,
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("topicName")
    val topicName: String?,
    @SerialName("lessons")
    val lessons: List<QuestionTopicLessonDto> = emptyList(),
    @SerialName("questionType")
    val questionType: QuestionType?,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty?,
    @SerialName("questionCount")
    val questionCount: Int,
    @SerialName("displayOrder")
    val displayOrder: Int
)

fun AdminBlueprintRuleDto.toDomain() = AdminBlueprintRule(
    id = id,
    topicId = topicId,
    topicName = topicName?.ifEmpty { null },
    lessons = lessons.map { it.toDomain() },
    questionType = questionType,
    difficulty = difficulty,
    questionCount = questionCount,
    displayOrder = displayOrder
)
