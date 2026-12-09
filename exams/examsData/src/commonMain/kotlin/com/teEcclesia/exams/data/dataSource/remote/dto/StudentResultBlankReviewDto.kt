package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.StudentResultBlankReview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentResultBlankReviewDto(
    @SerialName("blankIndex")
    val blankIndex: Int,
    @SerialName("studentText")
    val studentText: String,
    @SerialName("acceptedAnswers")
    val acceptedAnswers: List<String>,
    @SerialName("isItemCorrect")
    val isItemCorrect: Boolean?
)

fun StudentResultBlankReviewDto.toDomain() = StudentResultBlankReview(
    blankIndex = blankIndex,
    studentText = studentText,
    acceptedAnswers = acceptedAnswers,
    isItemCorrect = isItemCorrect
)
