package com.teEcclesia.exams.domain.model

data class ManualGradeImportPreview(
    val examId: Long,
    val totalRows: Int,
    val validCount: Int,
    val invalidCount: Int,
    val skippedEmptyRowsCount: Int,
    val unchangedCount: Int,
    val overwriteWarningCount: Int,
    val items: List<ParsedManualGradeImportItem>
)
