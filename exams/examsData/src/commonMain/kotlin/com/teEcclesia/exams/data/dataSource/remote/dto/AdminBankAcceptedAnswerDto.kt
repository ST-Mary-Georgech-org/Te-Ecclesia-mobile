package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminBankAcceptedAnswer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBankAcceptedAnswerDto(
    @SerialName("id")
    val id: Long,
    @SerialName("blankIndex")
    val blankIndex: Int,
    @SerialName("acceptedText")
    val acceptedText: String
)

fun AdminBankAcceptedAnswerDto.toDomain() = AdminBankAcceptedAnswer(
    id = id,
    blankIndex = blankIndex,
    acceptedText = acceptedText
)
