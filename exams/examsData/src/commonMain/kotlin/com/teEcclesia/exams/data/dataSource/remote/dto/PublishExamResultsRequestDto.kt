package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.PublishExamResultsParam
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublishExamResultsRequestDto(
    @SerialName("visibilityMode")
    val visibilityMode: ResultVisibilityMode,
    @SerialName("showCorrectAnswers")
    val showCorrectAnswers: Boolean,
    @SerialName("notifyStudents")
    val notifyStudents: Boolean
)

fun PublishExamResultsParam.toDto() = PublishExamResultsRequestDto(
    visibilityMode = visibilityMode,
    showCorrectAnswers = showCorrectAnswers,
    notifyStudents = notifyStudents
)
