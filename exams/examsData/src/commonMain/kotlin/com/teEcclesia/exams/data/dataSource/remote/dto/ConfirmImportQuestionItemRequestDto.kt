package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ConfirmImportQuestionItemParam
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmImportQuestionItemRequestDto(
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("topicName")
    val topicName: String?,
    @SerialName("lessonId")
    val lessonId: Long?,
    @SerialName("lessonNumber")
    val lessonNumber: Int?,
    @SerialName("lessonTitle")
    val lessonTitle: String?,
    @SerialName("questionType")
    val questionType: QuestionType,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty,
    @SerialName("questionText")
    val questionText: String,
    @SerialName("basePoints")
    val basePoints: Double,
    @SerialName("hint")
    val hint: String?,
    @SerialName("imageUrl")
    val imageUrl: String?,
    @SerialName("isAutoGraded")
    val isAutoGraded: Boolean,
    @SerialName("shuffleOptions")
    val shuffleOptions: Boolean,
    @SerialName("allowPartialCredit")
    val allowPartialCredit: Boolean,
    @SerialName("correctBoolean")
    val correctBoolean: Boolean?,
    @SerialName("caseSensitive")
    val caseSensitive: Boolean,
    @SerialName("normalizeArabic")
    val normalizeArabic: Boolean,
    @SerialName("normalizeCopticDiacritics")
    val normalizeCopticDiacritics: Boolean,
    @SerialName("allowedFileTypes")
    val allowedFileTypes: String?,
    @SerialName("maxAudioDurationSeconds")
    val maxAudioDurationSeconds: Int?,
    @SerialName("options")
    val options: List<SaveBankQuestionOptionRequestDto>,
    @SerialName("acceptedAnswers")
    val acceptedAnswers: List<SaveBankQuestionAcceptedAnswerRequestDto>
)

fun ConfirmImportQuestionItemParam.toDto() = ConfirmImportQuestionItemRequestDto(
    topicId = topicId,
    topicName = topicName?.ifEmpty { null },
    lessonId = lessonId,
    lessonNumber = lessonNumber,
    lessonTitle = lessonTitle?.ifEmpty { null },
    questionType = questionType,
    difficulty = difficulty,
    questionText = questionText,
    basePoints = basePoints,
    hint = hint?.ifEmpty { null },
    imageUrl = imageUrl?.ifEmpty { null },
    isAutoGraded = isAutoGraded,
    shuffleOptions = shuffleOptions,
    allowPartialCredit = allowPartialCredit,
    correctBoolean = correctBoolean,
    caseSensitive = caseSensitive,
    normalizeArabic = normalizeArabic,
    normalizeCopticDiacritics = normalizeCopticDiacritics,
    allowedFileTypes = allowedFileTypes?.ifEmpty { null },
    maxAudioDurationSeconds = maxAudioDurationSeconds,
    options = options.map { it.toDto() },
    acceptedAnswers = acceptedAnswers.map { it.toDto() }
)
