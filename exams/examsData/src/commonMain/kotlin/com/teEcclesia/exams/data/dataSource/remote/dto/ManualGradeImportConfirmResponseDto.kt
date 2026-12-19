package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ManualGradeImportConfirmResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ManualGradeImportConfirmResponseDto(
    @SerialName("gradedAnswersCount")
    val gradedAnswersCount: Int,
    @SerialName("updatedAttemptsCount")
    val updatedAttemptsCount: Int,
    @SerialName("fullyGradedAttemptsCount")
    val fullyGradedAttemptsCount: Int,
    @SerialName("skippedUnchangedCount")
    val skippedUnchangedCount: Int
)

fun ManualGradeImportConfirmResponseDto.toDomain() = ManualGradeImportConfirmResult(
    gradedAnswersCount = gradedAnswersCount,
    updatedAttemptsCount = updatedAttemptsCount,
    fullyGradedAttemptsCount = fullyGradedAttemptsCount,
    skippedUnchangedCount = skippedUnchangedCount
)
