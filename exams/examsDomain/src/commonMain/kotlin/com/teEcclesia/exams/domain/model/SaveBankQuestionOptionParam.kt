package com.teEcclesia.exams.domain.model

data class SaveBankQuestionOptionParam(
    val optionText: String,
    val imageUrl: String?,
    val matchText: String?,
    val displayOrder: Int,
    val correctOrder: Int?,
    val isCorrect: Boolean
)
