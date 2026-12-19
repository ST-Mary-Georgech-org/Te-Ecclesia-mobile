package com.teEcclesia.exams.presentation.screen.adminImportManualGrades

import com.teEcclesia.exams.domain.model.ManualGradingExportScope
import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem

interface AdminImportManualGradesInteractionListener {
    fun onClickBack()
    fun onSelectExportScope(scope: ManualGradingExportScope)
    fun onClickExportSheet()
    fun onClickSelectExcelFile()
    fun onSelectFilter(filter: ImportManualGradeFilter)
    fun onClickEditItem(item: ParsedManualGradeImportItem)
    fun onClickRemoveItem(item: ParsedManualGradeImportItem)
    fun onClickExcludeInvalidRows()
    fun onClickSaveGrades()
    fun onDismissEditSheet()
    fun onSaveEditSheet()
    fun onEditDraftScoreChange(value: String)
}
