package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminPinnedQuestion
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminPinnedQuestionDto(
    @SerialName("id")
    val id: Long,
    @SerialName("questionId")
    val questionId: Long,
    @SerialName("questionText")
    val questionText: String,
    @SerialName("questionType")
    val questionType: QuestionType,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty,
    @SerialName("basePoints")
    val basePoints: Double,
    @SerialName("displayOrder")
    val displayOrder: Int
)

fun AdminPinnedQuestionDto.toDomain() = AdminPinnedQuestion(
    id = id,
    questionId = questionId,
    questionText = questionText,
    questionType = questionType,
    difficulty = difficulty,
    basePoints = basePoints,
    displayOrder = displayOrder
)
