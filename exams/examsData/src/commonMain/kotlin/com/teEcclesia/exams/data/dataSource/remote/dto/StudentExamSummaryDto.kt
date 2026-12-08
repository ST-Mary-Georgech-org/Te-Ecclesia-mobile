package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentExamSummaryDto(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("startAt")
    val startAt: String,
    @SerialName("endAt")
    val endAt: String,
    @SerialName("status")
    val status: StudentExamStatus,
    @SerialName("questionCount")
    val questionCount: Int,
    @SerialName("blockInfo")
    val blockInfo: StudentExamBlockInfoDto? = null
)

fun StudentExamSummaryDto.toDomain() = StudentExamSummary(
    id = id,
    title = title,
    description = description?.ifEmpty { null },
    totalScore = totalScore,
    startAt = startAt.toLocalDateTimeOrDefault(),
    endAt = endAt.toLocalDateTimeOrDefault(),
    status = status,
    questionCount = questionCount,
    blockInfo = blockInfo?.toDomain()
)
