package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades

import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem

interface AdminImportDirectGradesInteractionListener {
    fun onClickBack()
    fun onClickDownloadTemplate()
    fun onClickSelectExcelFile()
    fun onSelectFilter(filter: ImportDirectGradeFilter)
    fun onClickEditItem(item: ParsedDirectGradeImportItem)
    fun onClickRemoveItem(item: ParsedDirectGradeImportItem)
    fun onClickExcludeInvalidRows()
    fun onClickSaveGrades()
    fun onDismissEditSheet()
    fun onSaveEditSheet()
    fun onEditDraftScoreChange(value: String)
    fun onEditDraftAbsentToggle(absent: Boolean)
    fun onEditDraftNotesChange(value: String)
}
