package com.teEcclesia.exams.domain.model

data class AdminBlankAnswerReview(
    val blankIndex: Int,
    val studentText: String,
    val acceptedAnswers: List<String>,
    val isItemCorrect: Boolean?
)
