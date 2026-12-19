package com.teEcclesia.exams.presentation.screen.adminImportManualGrades

import com.teEcclesia.exams.domain.model.ManualGradeImportPreview
import com.teEcclesia.exams.domain.model.ManualGradingExportScope
import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
import com.teEcclesia.exams.domain.validation.ExcelFileValidationError
import com.teEcclesia.shared.domain.model.SafeByteArray
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.manual_grading_scope_all
import teecclesia.designsystem.generated.resources.manual_grading_scope_pending

data class AdminImportManualGradesUiState(
    val examId: Long = 0L,
    val examTitle: String = "",
    val exportScope: ManualGradingExportScope = ManualGradingExportScope.PENDING_ONLY,
    val hideStudentIdentity: Boolean = true,
    val selectedFileName: String? = null,
    val fileValidationError: ExcelFileValidationError? = null,
    val isExportingSheet: Boolean = false,
    val isUploadingPreview: Boolean = false,
    val isSavingGrades: Boolean = false,
    val preview: ManualGradeImportPreview? = null,
    val items: List<ParsedManualGradeImportItem> = emptyList(),
    val selectedFilter: ImportManualGradeFilter = ImportManualGradeFilter.ALL,
    val editingDraft: EditManualGradeDraft? = null,
    val zoomImageUrl: String? = null,
    val isPdfViewerVisible: Boolean = false,
    val pdfBytes: SafeByteArray? = null,
    val isLoadingPdf: Boolean = false,
    val isPdfError: Boolean = false,
    val activePdfUrl: String? = null
) {
    val duplicateAnswerIds: Set<Long>
        get() {
            val seen = mutableSetOf<Long>()
            val duplicates = mutableSetOf<Long>()
            for (item in items) {
                val id = item.answerId ?: continue
                if (!seen.add(id)) {
                    duplicates.add(id)
                }
            }
            return duplicates
        }

    val validCount: Int
        get() = items.count(::isRowValid)

    val invalidCount: Int
        get() = items.count { !isRowValid(it) }

    val updatesExistingCount: Int
        get() = items.count { it.currentEarnedPoints != null && it.warnings.isNotEmpty() }

    val skippedEmptyRowsCount: Int
        get() = preview?.skippedEmptyRowsCount ?: 0

    val unchangedCount: Int
        get() = preview?.unchangedCount ?: 0

    val filteredItems: List<ParsedManualGradeImportItem>
        get() = when (selectedFilter) {
            ImportManualGradeFilter.ALL -> items
            ImportManualGradeFilter.VALID -> items.filter(::isRowValid)
            ImportManualGradeFilter.INVALID -> items.filterNot(::isRowValid)
            ImportManualGradeFilter.UPDATES_EXISTING -> items.filter {
                it.currentEarnedPoints != null && it.warnings.isNotEmpty()
            }
        }

    val canSave: Boolean
        get() = items.isNotEmpty() && invalidCount == 0 && !isSavingGrades && !isUploadingPreview

    fun isRowValid(item: ParsedManualGradeImportItem): Boolean {
        val answerId = item.answerId ?: return false
        val isDuplicate = answerId in duplicateAnswerIds
        return item.valid && item.newEarnedPoints != null && !isDuplicate
    }
}

fun ManualGradingExportScope.toLabelResource(): StringResource {
    return when (this) {
        ManualGradingExportScope.PENDING_ONLY -> Res.string.manual_grading_scope_pending
        ManualGradingExportScope.ALL -> Res.string.manual_grading_scope_all
    }
}
