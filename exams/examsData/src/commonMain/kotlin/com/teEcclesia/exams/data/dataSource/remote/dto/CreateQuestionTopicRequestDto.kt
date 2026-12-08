package com.teEcclesia.exams.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateQuestionTopicRequestDto(
    @SerialName("name")
    val name: String
)
