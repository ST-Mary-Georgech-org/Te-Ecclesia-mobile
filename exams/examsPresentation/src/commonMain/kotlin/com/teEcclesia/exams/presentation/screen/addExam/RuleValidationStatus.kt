package com.teEcclesia.exams.presentation.screen.addExam

data class RuleValidationStatus(
    val availableCount: Int,
    val isInsufficient: Boolean,
    val isDuplicate: Boolean
)
