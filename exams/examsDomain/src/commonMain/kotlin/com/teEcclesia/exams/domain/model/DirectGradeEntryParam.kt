package com.teEcclesia.exams.domain.model

data class DirectGradeEntryParam(
    val studentId: String,
    val score: Double?,
    val absent: Boolean,
    val notes: String?
)
