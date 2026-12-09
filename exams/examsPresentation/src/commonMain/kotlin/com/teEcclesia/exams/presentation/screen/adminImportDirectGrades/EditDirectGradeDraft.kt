package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades

import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import com.teEcclesia.exams.domain.validation.DirectGradeValidationError
import com.teEcclesia.exams.presentation.shared.mapper.formatScore

data class EditDirectGradeDraft(
    val rowNumber: Int,
    val studentName: String?,
    val studentCode: String,
    val scoreInput: String,
    val absent: Boolean,
    val notes: String,
    val validationError: DirectGradeValidationError?
) {
    companion object {
        fun fromParsedItem(
            item: ParsedDirectGradeImportItem,
            validationError: DirectGradeValidationError?
        ): EditDirectGradeDraft {
            return EditDirectGradeDraft(
                rowNumber = item.rowNumber,
                studentName = item.studentName,
                studentCode = item.studentCode,
                scoreInput = item.score?.formatScore().orEmpty(),
                absent = item.absent,
                notes = item.notes.orEmpty(),
                validationError = validationError
            )
        }
    }
}
