package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SaveDirectGradesResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SaveDirectGradesResponseDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("savedCount")
    val savedCount: Int,
    @SerialName("gradedCount")
    val gradedCount: Int,
    @SerialName("absentCount")
    val absentCount: Int
)

fun SaveDirectGradesResponseDto.toDomain() = SaveDirectGradesResult(
    examId = examId,
    savedCount = savedCount,
    gradedCount = gradedCount,
    absentCount = absentCount
)
