package com.teEcclesia.exams.domain.model

data class DirectGradeImportPreview(
    val examId: Long,
    val maxScore: Double,
    val totalRows: Int,
    val validCount: Int,
    val invalidCount: Int,
    val skippedEmptyRowsCount: Int,
    val items: List<ParsedDirectGradeImportItem>
)
