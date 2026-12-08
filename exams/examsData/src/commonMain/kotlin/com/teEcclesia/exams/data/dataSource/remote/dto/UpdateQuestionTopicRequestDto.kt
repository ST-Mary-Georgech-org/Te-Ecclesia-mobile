package com.teEcclesia.exams.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateQuestionTopicRequestDto(
    @SerialName("name")
    val name: String
)
