package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ManualGradeEntryParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ManualGradeImportItemRequestDto(
    @SerialName("answerId")
    val answerId: Long,
    @SerialName("earnedPoints")
    val earnedPoints: Double,
    @SerialName("feedback")
    val feedback: String?
)

fun ManualGradeEntryParam.toDto() = ManualGradeImportItemRequestDto(
    answerId = answerId,
    earnedPoints = earnedPoints,
    feedback = feedback?.trim()?.ifEmpty { null }
)
