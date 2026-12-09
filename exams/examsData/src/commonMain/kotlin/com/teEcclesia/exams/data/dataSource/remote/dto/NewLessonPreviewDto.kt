package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.NewLessonPreview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewLessonPreviewDto(
    @SerialName("topicName")
    val topicName: String,
    @SerialName("lessonNumber")
    val lessonNumber: Int,
    @SerialName("lessonTitle")
    val lessonTitle: String?
)

fun NewLessonPreviewDto.toDomain() = NewLessonPreview(
    topicName = topicName,
    lessonNumber = lessonNumber,
    lessonTitle = lessonTitle?.ifEmpty { null }
)
