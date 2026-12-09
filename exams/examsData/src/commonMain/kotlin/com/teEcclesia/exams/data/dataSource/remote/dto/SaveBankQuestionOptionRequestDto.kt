package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SaveBankQuestionOptionParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SaveBankQuestionOptionRequestDto(
    @SerialName("optionText")
    val optionText: String,
    @SerialName("imageUrl")
    val imageUrl: String?,
    @SerialName("matchText")
    val matchText: String?,
    @SerialName("displayOrder")
    val displayOrder: Int,
    @SerialName("correctOrder")
    val correctOrder: Int?,
    @SerialName("isCorrect")
    val isCorrect: Boolean
)

fun SaveBankQuestionOptionParam.toDto() = SaveBankQuestionOptionRequestDto(
    optionText = optionText,
    imageUrl = imageUrl?.ifEmpty { null },
    matchText = matchText?.ifEmpty { null },
    displayOrder = displayOrder,
    correctOrder = correctOrder,
    isCorrect = isCorrect
)

fun SaveBankQuestionOptionRequestDto.toDomain() = SaveBankQuestionOptionParam(
    optionText = optionText,
    imageUrl = imageUrl?.ifEmpty { null },
    matchText = matchText?.ifEmpty { null },
    displayOrder = displayOrder,
    correctOrder = correctOrder,
    isCorrect = isCorrect
)
