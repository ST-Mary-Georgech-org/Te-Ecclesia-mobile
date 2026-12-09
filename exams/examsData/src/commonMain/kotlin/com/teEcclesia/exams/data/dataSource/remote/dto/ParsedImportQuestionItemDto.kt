package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParsedImportQuestionItemDto(
    @SerialName("rowNumber")
    val rowNumber: Int,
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
    @SerialName("isNewTopic")
    val isNewTopic: Boolean,
    @SerialName("isNewLesson")
    val isNewLesson: Boolean,
    @SerialName("questionType")
    val questionType: QuestionType?,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty?,
    @SerialName("questionText")
    val questionText: String,
    @SerialName("basePoints")
    val basePoints: Double,
    @SerialName("hint")
    val hint: String?,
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
    val acceptedAnswers: List<SaveBankQuestionAcceptedAnswerRequestDto>,
    @SerialName("valid")
    val valid: Boolean,
    @SerialName("errors")
    val errors: List<String>,
    @SerialName("warnings")
    val warnings: List<String>
)

fun ParsedImportQuestionItemDto.toDomain() = ParsedImportQuestionItem(
    rowNumber = rowNumber,
    topicId = topicId,
    topicName = topicName?.ifEmpty { null },
    lessonId = lessonId,
    lessonNumber = lessonNumber,
    lessonTitle = lessonTitle?.ifEmpty { null },
    isNewTopic = isNewTopic,
    isNewLesson = isNewLesson,
    questionType = questionType,
    difficulty = difficulty,
    questionText = questionText,
    basePoints = basePoints,
    hint = hint?.ifEmpty { null },
    isAutoGraded = isAutoGraded,
    shuffleOptions = shuffleOptions,
    allowPartialCredit = allowPartialCredit,
    correctBoolean = correctBoolean,
    caseSensitive = caseSensitive,
    normalizeArabic = normalizeArabic,
    normalizeCopticDiacritics = normalizeCopticDiacritics,
    allowedFileTypes = allowedFileTypes?.ifEmpty { null },
    maxAudioDurationSeconds = maxAudioDurationSeconds,
    options = options.map { it.toDomain() },
    acceptedAnswers = acceptedAnswers.map { it.toDomain() },
    valid = valid,
    errors = errors,
    warnings = warnings
)
