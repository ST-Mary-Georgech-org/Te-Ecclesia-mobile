package com.teEcclesia.exams.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateTopicLessonRequestDto(
    @SerialName("lessonNumber")
    val lessonNumber: Int,
    @SerialName("title")
    val title: String?
)
