package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.TakeExamMatchingRightItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TakeExamMatchingRightItemDto(
    @SerialName("matchKey")
    val matchKey: String,
    @SerialName("text")
    val text: String
)

fun TakeExamMatchingRightItemDto.toDomain() = TakeExamMatchingRightItem(
    matchKey = matchKey,
    text = text
)

fun TakeExamMatchingRightItem.toDto() = TakeExamMatchingRightItemDto(
    matchKey = matchKey,
    text = text
)
