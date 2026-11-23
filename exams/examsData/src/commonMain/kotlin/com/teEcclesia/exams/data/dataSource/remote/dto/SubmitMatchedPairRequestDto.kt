package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SubmitMatchedPairParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitMatchedPairRequestDto(
    @SerialName("leftOptionId")
    val leftOptionId: Long,
    @SerialName("rightMatchKey")
    val rightMatchKey: String
)

fun SubmitMatchedPairParam.toDto() = SubmitMatchedPairRequestDto(
    leftOptionId = leftOptionId,
    rightMatchKey = rightMatchKey
)
