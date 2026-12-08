package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.GradeSubmissionParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GradeSubmissionRequestDto(
    @SerialName("grades")
    val grades: List<GradeAnswerRequestDto>
)

fun GradeSubmissionParam.toDto() = GradeSubmissionRequestDto(
    grades = grades.map { it.toDto() }
)
