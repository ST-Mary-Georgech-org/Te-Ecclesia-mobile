package com.teEcclesia.exams.domain.model

data class StudentResultBlankReview(
    val blankIndex: Int,
    val studentText: String,
    val acceptedAnswers: List<String>,
    val isItemCorrect: Boolean?
)
