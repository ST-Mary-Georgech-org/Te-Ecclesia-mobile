package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades

import com.teEcclesia.exams.domain.model.DirectGradeImportPreview
import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import com.teEcclesia.exams.domain.validation.DirectGradeValidationError
import com.teEcclesia.exams.domain.validation.DirectGradeValidator
import com.teEcclesia.exams.domain.validation.ExcelFileValidationError
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_direct_grade_duplicate_code
import teecclesia.designsystem.generated.resources.error_direct_grade_invalid_format
import teecclesia.designsystem.generated.resources.error_direct_grade_out_of_range
import teecclesia.designsystem.generated.resources.error_direct_grade_score_required
import teecclesia.designsystem.generated.resources.error_excel_empty_file
import teecclesia.designsystem.generated.resources.error_excel_empty_name
import teecclesia.designsystem.generated.resources.error_excel_invalid_extension
import teecclesia.designsystem.generated.resources.error_excel_too_large

data class AdminImportDirectGradesUiState(
    val examId: Long = 0L,
    val examTitle: String = "",
    val maxScore: Double = 0.0,
    val selectedFileName: String? = null,
    val fileValidationError: ExcelFileValidationError? = null,
    val isDownloadingTemplate: Boolean = false,
    val isUploadingPreview: Boolean = false,
    val isSavingGrades: Boolean = false,
    val preview: DirectGradeImportPreview? = null,
    val items: List<ParsedDirectGradeImportItem> = emptyList(),
    val selectedFilter: ImportDirectGradeFilter = ImportDirectGradeFilter.ALL,
    val editingDraft: EditDirectGradeDraft? = null
) {
    val duplicateCodes: Set<String>
        get() = DirectGradeValidator.findDuplicateStudentCodes(items)

    val validCount: Int
        get() = items.count { isRowValid(it) }

    val invalidCount: Int
        get() = items.count { !isRowValid(it) }

    val updatesExistingCount: Int
        get() = items.count { it.existingScore != null || it.existingAbsent }

    val skippedEmptyRowsCount: Int
        get() = preview?.skippedEmptyRowsCount ?: 0

    val filteredItems: List<ParsedDirectGradeImportItem>
        get() = when (selectedFilter) {
            ImportDirectGradeFilter.ALL -> items
            ImportDirectGradeFilter.VALID -> items.filter(::isRowValid)
            ImportDirectGradeFilter.INVALID -> items.filterNot(::isRowValid)
            ImportDirectGradeFilter.UPDATES_EXISTING -> items.filter {
                it.existingScore != null || it.existingAbsent
            }
        }

    val canSave: Boolean
        get() = items.isNotEmpty() && invalidCount == 0 && !isSavingGrades && !isUploadingPreview

    fun isRowValid(item: ParsedDirectGradeImportItem): Boolean {
        val isDuplicate = item.studentCode.trim().uppercase() in duplicateCodes
        return item.valid && item.studentId != null && !isDuplicate
    }
}

fun ExcelFileValidationError.toStringResource(): StringResource {
    return when (this) {
        ExcelFileValidationError.EMPTY_FILE_NAME -> Res.string.error_excel_empty_name
        ExcelFileValidationError.INVALID_EXTENSION -> Res.string.error_excel_invalid_extension
        ExcelFileValidationError.EMPTY_FILE -> Res.string.error_excel_empty_file
        ExcelFileValidationError.FILE_TOO_LARGE -> Res.string.error_excel_too_large
    }
}

fun DirectGradeValidationError.toStringResource(): StringResource {
    return when (this) {
        DirectGradeValidationError.SCORE_REQUIRED -> Res.string.error_direct_grade_score_required
        DirectGradeValidationError.INVALID_SCORE_FORMAT -> Res.string.error_direct_grade_invalid_format
        DirectGradeValidationError.SCORE_OUT_OF_RANGE -> Res.string.error_direct_grade_out_of_range
        DirectGradeValidationError.DUPLICATE_STUDENT_CODE -> Res.string.error_direct_grade_duplicate_code
    }
}
