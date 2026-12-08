package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.CreatePinnedQuestionParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreatePinnedQuestionRequestDto(
    @SerialName("questionId")
    val questionId: Long,
    @SerialName("displayOrder")
    val displayOrder: Int
)

fun CreatePinnedQuestionParam.toDto() = CreatePinnedQuestionRequestDto(
    questionId = questionId,
    displayOrder = displayOrder
)
