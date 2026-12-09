package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.StudentResultOptionReview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentResultOptionReviewDto(
    @SerialName("id")
    val id: Long,
    @SerialName("optionText")
    val optionText: String,
    @SerialName("matchText")
    val matchText: String?,
    @SerialName("correctOrder")
    val correctOrder: Int?,
    @SerialName("isCorrectOption")
    val isCorrectOption: Boolean?,
    @SerialName("wasSelectedByStudent")
    val wasSelectedByStudent: Boolean,
    @SerialName("studentMatchedText")
    val studentMatchedText: String?,
    @SerialName("studentOrder")
    val studentOrder: Int?,
    @SerialName("isItemCorrect")
    val isItemCorrect: Boolean?
)

fun StudentResultOptionReviewDto.toDomain() = StudentResultOptionReview(
    id = id,
    optionText = optionText,
    matchText = matchText?.ifEmpty { null },
    correctOrder = correctOrder,
    isCorrectOption = isCorrectOption,
    wasSelectedByStudent = wasSelectedByStudent,
    studentMatchedText = studentMatchedText?.ifEmpty { null },
    studentOrder = studentOrder,
    isItemCorrect = isItemCorrect
)
