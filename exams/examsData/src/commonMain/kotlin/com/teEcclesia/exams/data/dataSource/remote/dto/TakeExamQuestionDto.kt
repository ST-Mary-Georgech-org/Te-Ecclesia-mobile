package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.TakeExamQuestion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TakeExamQuestionDto(
    @SerialName("id")
    val id: Long,
    @SerialName("questionType")
    val questionType: QuestionType,
    @SerialName("questionText")
    val questionText: String,
    @SerialName("questionOrder")
    val questionOrder: Int,
    @SerialName("scaledPoints")
    val scaledPoints: Double? = null,
    @SerialName("hint")
    val hint: String?,
    @SerialName("imageUrl")
    val imageUrl: String?,
    @SerialName("options")
    val options: List<TakeExamOptionDto>,
    @SerialName("matchingLeftItems")
    val matchingLeftItems: List<TakeExamOptionDto>,
    @SerialName("matchingRightItems")
    val matchingRightItems: List<TakeExamMatchingRightItemDto>,
    @SerialName("blankCount")
    val blankCount: Int,
    @SerialName("allowedFileTypes")
    val allowedFileTypes: String?,
    @SerialName("maxAudioDurationSeconds")
    val maxAudioDurationSeconds: Int?
)

fun TakeExamQuestionDto.toDomain() = TakeExamQuestion(
    id = id,
    questionType = questionType,
    questionText = questionText,
    questionOrder = questionOrder,
    scaledPoints = scaledPoints,
    hint = hint?.ifEmpty { null },
    imageUrl = imageUrl?.ifEmpty { null },
    options = options.map { it.toDomain() },
    matchingLeftItems = matchingLeftItems.map { it.toDomain() },
    matchingRightItems = matchingRightItems.map { it.toDomain() },
    blankCount = blankCount,
    allowedFileTypes = allowedFileTypes?.ifEmpty { null },
    maxAudioDurationSeconds = maxAudioDurationSeconds
)

fun TakeExamQuestion.toDto() = TakeExamQuestionDto(
    id = id,
    questionType = questionType,
    questionText = questionText,
    questionOrder = questionOrder,
    scaledPoints = scaledPoints,
    hint = hint,
    imageUrl = imageUrl,
    options = options.map { it.toDto() },
    matchingLeftItems = matchingLeftItems.map { it.toDto() },
    matchingRightItems = matchingRightItems.map { it.toDto() },
    blankCount = blankCount,
    allowedFileTypes = allowedFileTypes,
    maxAudioDurationSeconds = maxAudioDurationSeconds
)
