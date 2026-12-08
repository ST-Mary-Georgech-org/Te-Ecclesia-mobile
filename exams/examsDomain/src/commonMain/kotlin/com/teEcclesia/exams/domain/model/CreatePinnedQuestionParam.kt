package com.teEcclesia.exams.domain.model

data class CreatePinnedQuestionParam(
    val questionId: Long,
    val displayOrder: Int
)
