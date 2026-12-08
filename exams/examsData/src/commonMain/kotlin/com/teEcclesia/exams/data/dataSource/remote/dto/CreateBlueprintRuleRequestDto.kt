package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.CreateBlueprintRuleParam
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateBlueprintRuleRequestDto(
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("lessonIds")
    val lessonIds: List<Long>,
    @SerialName("questionType")
    val questionType: QuestionType?,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty?,
    @SerialName("questionCount")
    val questionCount: Int,
    @SerialName("displayOrder")
    val displayOrder: Int
)

fun CreateBlueprintRuleParam.toDto() = CreateBlueprintRuleRequestDto(
    topicId = topicId,
    lessonIds = lessonIds,
    questionType = questionType,
    difficulty = difficulty,
    questionCount = questionCount,
    displayOrder = displayOrder
)
