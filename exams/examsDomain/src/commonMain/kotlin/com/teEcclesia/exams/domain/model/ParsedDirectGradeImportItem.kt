package com.teEcclesia.exams.domain.model

data class ParsedDirectGradeImportItem(
    val rowNumber: Int,
    val studentId: String?,
    val studentCode: String,
    val studentName: String?,
    val deaconsYearName: String?,
    val score: Double?,
    val absent: Boolean,
    val notes: String?,
    val existingScore: Double?,
    val existingAbsent: Boolean,
    val valid: Boolean,
    val errors: List<String>,
    val warnings: List<String>
)
