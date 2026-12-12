package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.TakeExam
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import com.teEcclesia.shared.domain.utils.toUtcInstant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TakeExamDto(
    @SerialName("id")
    val id: Long,
    @SerialName("attemptId")
    val attemptId: String,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("showQuestionPoints")
    val showQuestionPoints: Boolean = false,
    @SerialName("startAt")
    val startAt: String,
    @SerialName("endAt")
    val endAt: String,
    @SerialName("durationMinutes")
    val durationMinutes: Int? = null,
    @SerialName("startedAt")
    val startedAt: String? = null,
    @SerialName("effectiveEndAt")
    val effectiveEndAt: String? = null,
    @SerialName("resourceUrl")
    val resourceUrl: String? = null,
    @SerialName("resourceLabel")
    val resourceLabel: String? = null,
    @SerialName("questions")
    val questions: List<TakeExamQuestionDto>
)

fun TakeExamDto.toDomain() = TakeExam(
    id = id,
    attemptId = attemptId,
    title = title,
    description = description?.ifEmpty { null },
    totalScore = totalScore,
    showQuestionPoints = showQuestionPoints,
    startAt = startAt.toLocalDateTimeOrDefault(),
    endAt = endAt.toLocalDateTimeOrDefault(),
    durationMinutes = durationMinutes,
    startedAt = startedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    effectiveEndAt = effectiveEndAt?.ifEmpty { null }?.toLocalDateTimeOrDefault() ?: endAt.toLocalDateTimeOrDefault(),
    resourceUrl = resourceUrl?.ifEmpty { null },
    resourceLabel = resourceLabel?.ifEmpty { null },
    questions = questions.map { it.toDomain() }
)

fun TakeExam.toDto() = TakeExamDto(
    id = id,
    attemptId = attemptId,
    title = title,
    description = description,
    totalScore = totalScore,
    showQuestionPoints = showQuestionPoints,
    startAt = startAt.toUtcInstant().toString(),
    endAt = endAt.toUtcInstant().toString(),
    durationMinutes = durationMinutes,
    startedAt = startedAt?.toUtcInstant()?.toString(),
    effectiveEndAt = effectiveEndAt.toUtcInstant().toString(),
    resourceUrl = resourceUrl,
    resourceLabel = resourceLabel,
    questions = questions.map { it.toDto() }
)
