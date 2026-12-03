package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SaveBankQuestionRequestDto(
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("lessonId")
    val lessonId: Long?,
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

fun SaveBankQuestionParam.toDto() = SaveBankQuestionRequestDto(
    topicId = topicId,
    lessonId = lessonId,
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
