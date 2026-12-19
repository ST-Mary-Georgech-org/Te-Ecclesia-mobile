package com.teEcclesia.exams.presentation.screen.adminImportManualGrades

import com.teEcclesia.exams.domain.validation.DirectGradeValidationError

data class EditManualGradeDraft(
    val rowNumber: Int,
    val answerId: Long,
    val studentName: String?,
    val studentCode: String?,
    val questionOrder: Int?,
    val maxPoints: Double,
    val scoreInput: String,
    val feedbackInput: String,
    val validationError: DirectGradeValidationError?
)
