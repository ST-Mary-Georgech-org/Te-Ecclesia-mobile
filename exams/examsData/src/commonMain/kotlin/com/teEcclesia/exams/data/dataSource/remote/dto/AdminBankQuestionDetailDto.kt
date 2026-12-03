package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminBankQuestionDetail
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBankQuestionDetailDto(
    @SerialName("id")
    val id: Long,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("topicName")
    val topicName: String?,
    @SerialName("lessonId")
    val lessonId: Long? = null,
    @SerialName("lessonNumber")
    val lessonNumber: Int? = null,
    @SerialName("lessonTitle")
    val lessonTitle: String? = null,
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
    @SerialName("imagePath")
    val imagePath: String?,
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
    val normalizeCopticDiacritics: Boolean = true,
    @SerialName("allowedFileTypes")
    val allowedFileTypes: String?,
    @SerialName("maxAudioDurationSeconds")
    val maxAudioDurationSeconds: Int?,
    @SerialName("version")
    val version: Int,
    @SerialName("options")
    val options: List<AdminBankQuestionOptionDto>,
    @SerialName("acceptedAnswers")
    val acceptedAnswers: List<AdminBankAcceptedAnswerDto>
)

fun AdminBankQuestionDetailDto.toDomain() = AdminBankQuestionDetail(
    id = id,
    levelId = levelId,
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
    imagePath = imagePath?.ifEmpty { null },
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
    version = version,
    options = options.map { it.toDomain() },
    acceptedAnswers = acceptedAnswers.map { it.toDomain() }
)
