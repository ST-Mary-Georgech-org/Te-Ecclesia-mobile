package com.teEcclesia.exams.domain.model

data class TakeExamQuestion(
    val id: Long,
    val questionType: QuestionType,
    val questionText: String,
    val questionOrder: Int,
    val scaledPoints: Double?,
    val hint: String?,
    val imageUrl: String?,
    val options: List<TakeExamOption>,
    val matchingLeftItems: List<TakeExamOption>,
    val matchingRightItems: List<TakeExamMatchingRightItem>,
    val blankCount: Int,
    val allowedFileTypes: String?,
    val maxAudioDurationSeconds: Int?
)
