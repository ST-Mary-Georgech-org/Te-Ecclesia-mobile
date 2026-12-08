package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminBankQuestionOption
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBankQuestionOptionDto(
    @SerialName("id")
    val id: Long,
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

fun AdminBankQuestionOptionDto.toDomain() = AdminBankQuestionOption(
    id = id,
    optionText = optionText,
    imageUrl = imageUrl?.ifEmpty { null },
    matchText = matchText?.ifEmpty { null },
    displayOrder = displayOrder,
    correctOrder = correctOrder,
    isCorrect = isCorrect
)
