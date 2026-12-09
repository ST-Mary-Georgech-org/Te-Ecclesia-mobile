package com.teEcclesia.exams.domain.model

data class StudentResultOptionReview(
    val id: Long,
    val optionText: String,
    val matchText: String?,
    val correctOrder: Int?,
    val isCorrectOption: Boolean?,
    val wasSelectedByStudent: Boolean,
    val studentMatchedText: String?,
    val studentOrder: Int?,
    val isItemCorrect: Boolean?
)
