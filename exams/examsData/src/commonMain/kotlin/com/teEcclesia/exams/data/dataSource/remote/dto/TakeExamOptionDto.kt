package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.TakeExamOption
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TakeExamOptionDto(
    @SerialName("id")
    val id: Long,
    @SerialName("optionText")
    val optionText: String,
    @SerialName("imageUrl")
    val imageUrl: String?
)

fun TakeExamOptionDto.toDomain() = TakeExamOption(
    id = id,
    optionText = optionText,
    imageUrl = imageUrl?.ifEmpty { null }
)

fun TakeExamOption.toDto() = TakeExamOptionDto(
    id = id,
    optionText = optionText,
    imageUrl = imageUrl
)
