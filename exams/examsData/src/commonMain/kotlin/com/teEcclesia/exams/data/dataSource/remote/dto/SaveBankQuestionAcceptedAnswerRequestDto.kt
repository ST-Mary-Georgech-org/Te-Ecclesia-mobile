package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SaveBankQuestionAcceptedAnswerParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SaveBankQuestionAcceptedAnswerRequestDto(
    @SerialName("blankIndex")
    val blankIndex: Int,
    @SerialName("acceptedText")
    val acceptedText: String
)

fun SaveBankQuestionAcceptedAnswerParam.toDto() = SaveBankQuestionAcceptedAnswerRequestDto(
    blankIndex = blankIndex,
    acceptedText = acceptedText
)

fun SaveBankQuestionAcceptedAnswerRequestDto.toDomain() = SaveBankQuestionAcceptedAnswerParam(
    blankIndex = blankIndex,
    acceptedText = acceptedText
)
