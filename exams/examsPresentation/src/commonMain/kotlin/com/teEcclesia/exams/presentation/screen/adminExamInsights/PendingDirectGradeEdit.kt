package com.teEcclesia.exams.presentation.screen.adminExamInsights

import com.teEcclesia.exams.domain.validation.DirectGradeValidationError

data class PendingDirectGradeEdit(
    val studentId: String,
    val scoreText: String,
    val absent: Boolean,
    val notes: String,
    val validationError: DirectGradeValidationError?
)
