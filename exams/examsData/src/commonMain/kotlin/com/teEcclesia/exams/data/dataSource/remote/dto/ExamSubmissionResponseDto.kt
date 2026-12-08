package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamSubmissionResult
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExamSubmissionResponseDto(
    @SerialName("attemptId")
    val attemptId: String,
    @SerialName("examId")
    val examId: Long,
    @SerialName("submittedAt")
    val submittedAt: String
)

fun ExamSubmissionResponseDto.toDomain() = ExamSubmissionResult(
    attemptId = attemptId,
    examId = examId,
    submittedAt = submittedAt.toLocalDateTimeOrDefault()
)
