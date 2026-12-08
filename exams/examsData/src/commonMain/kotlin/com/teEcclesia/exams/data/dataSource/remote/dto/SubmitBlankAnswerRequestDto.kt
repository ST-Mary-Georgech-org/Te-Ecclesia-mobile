package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SubmitBlankAnswerParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitBlankAnswerRequestDto(
    @SerialName("blankIndex")
    val blankIndex: Int,
    @SerialName("text")
    val text: String
)

fun SubmitBlankAnswerParam.toDto() = SubmitBlankAnswerRequestDto(
    blankIndex = blankIndex,
    text = text
)
