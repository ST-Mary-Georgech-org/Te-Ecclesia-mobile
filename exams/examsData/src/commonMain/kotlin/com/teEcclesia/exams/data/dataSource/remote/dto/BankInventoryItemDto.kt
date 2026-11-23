package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.BankInventoryItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BankInventoryItemDto(
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("lessonId")
    val lessonId: Long? = null,
    @SerialName("questionType")
    val questionType: QuestionType,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty,
    @SerialName("count")
    val count: Int
)

fun BankInventoryItemDto.toDomain() = BankInventoryItem(
    topicId = topicId,
    lessonId = lessonId,
    questionType = questionType,
    difficulty = difficulty,
    count = count
)
