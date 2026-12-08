package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.GradeAnswerParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GradeAnswerRequestDto(
    @SerialName("answerId")
    val answerId: Long,
    @SerialName("earnedPoints")
    val earnedPoints: Double,
    @SerialName("feedback")
    val feedback: String?
)

fun GradeAnswerParam.toDto() = GradeAnswerRequestDto(
    answerId = answerId,
    earnedPoints = earnedPoints,
    feedback = feedback?.ifEmpty { null }
)
