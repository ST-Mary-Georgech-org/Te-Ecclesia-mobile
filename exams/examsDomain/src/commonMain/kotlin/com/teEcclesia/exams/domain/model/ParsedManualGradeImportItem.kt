package com.teEcclesia.exams.domain.model

data class ParsedManualGradeImportItem(
    val rowNumber: Int,
    val answerId: Long?,
    val studentCode: String?,
    val studentName: String?,
    val questionOrder: Int?,
    val questionText: String?,
    val answerPreview: String?,
    val maxPoints: Double?,
    val currentEarnedPoints: Double?,
    val newEarnedPoints: Double?,
    val valid: Boolean,
    val errors: List<String>,
    val warnings: List<String>
)
