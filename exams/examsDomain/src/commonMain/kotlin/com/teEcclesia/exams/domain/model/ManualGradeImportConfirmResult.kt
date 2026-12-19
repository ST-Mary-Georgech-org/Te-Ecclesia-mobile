package com.teEcclesia.exams.domain.model

data class ManualGradeImportConfirmResult(
    val gradedAnswersCount: Int,
    val updatedAttemptsCount: Int,
    val fullyGradedAttemptsCount: Int,
    val skippedUnchangedCount: Int
)
