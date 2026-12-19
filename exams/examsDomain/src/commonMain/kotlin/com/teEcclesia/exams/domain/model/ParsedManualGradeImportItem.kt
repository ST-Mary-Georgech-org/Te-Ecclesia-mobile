package com.teEcclesia.exams.domain.model

data class ParsedManualGradeImportItem(
    val rowNumber: Int,
    val answerId: Long?,
    val studentCode: String?,
    val studentName: String?,
    val questionOrder: Int?,
    val questionType: QuestionType?,
    val questionText: String?,
    val answerPreview: String?,
    val fileUrl: String?,
    val fileName: String?,
    val fileMimeType: String?,
    val audioDurationSeconds: Int?,
    val maxPoints: Double?,
    val currentEarnedPoints: Double?,
    val newEarnedPoints: Double?,
    val currentFeedback: String?,
    val newFeedback: String?,
    val valid: Boolean,
    val errors: List<String>,
    val warnings: List<String>
)
