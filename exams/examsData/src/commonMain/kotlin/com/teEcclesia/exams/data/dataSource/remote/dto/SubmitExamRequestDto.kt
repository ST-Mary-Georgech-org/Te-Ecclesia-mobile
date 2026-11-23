package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SubmitExamParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitExamRequestDto(
    @SerialName("answers")
    val answers: List<SubmitAnswerRequestDto>
)

fun SubmitExamParam.toDto() = SubmitExamRequestDto(
    answers = answers.map { it.toDto() }
)

