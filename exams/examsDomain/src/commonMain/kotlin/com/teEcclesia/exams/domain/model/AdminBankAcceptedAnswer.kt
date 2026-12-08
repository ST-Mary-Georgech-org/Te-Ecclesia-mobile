package com.teEcclesia.exams.domain.model

data class AdminBankAcceptedAnswer(
    val id: Long,
    val blankIndex: Int,
    val acceptedText: String
)
