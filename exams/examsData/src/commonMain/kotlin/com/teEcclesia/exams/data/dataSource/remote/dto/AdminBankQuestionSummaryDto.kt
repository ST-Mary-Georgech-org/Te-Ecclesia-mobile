package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBankQuestionSummaryDto(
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
    @SerialName("isAutoGraded")
    val isAutoGraded: Boolean,
    @SerialName("hasImage")
    val hasImage: Boolean,
    @SerialName("hasHint")
    val hasHint: Boolean,
    @SerialName("version")
    val version: Int,
    @SerialName("createdAt")
    val createdAt: String
)

fun AdminBankQuestionSummaryDto.toDomain() = AdminBankQuestionSummary(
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
    isAutoGraded = isAutoGraded,
    hasImage = hasImage,
    hasHint = hasHint,
    version = version,
    createdAt = createdAt.toLocalDateTimeOrDefault()
)
