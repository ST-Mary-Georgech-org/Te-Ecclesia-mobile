package com.teEcclesia.exams.domain.model

data class AdminBankQuestionOption(
    val id: Long,
    val optionText: String,
    val imageUrl: String?,
    val matchText: String?,
    val displayOrder: Int,
    val correctOrder: Int?,
    val isCorrect: Boolean
)
