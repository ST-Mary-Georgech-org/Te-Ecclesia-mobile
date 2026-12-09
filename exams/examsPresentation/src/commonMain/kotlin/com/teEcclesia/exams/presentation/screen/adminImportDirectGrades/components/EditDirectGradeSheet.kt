package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import com.teEcclesia.exams.domain.validation.DirectGradeValidationError
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.AdminImportDirectGradesInteractionListener
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.EditDirectGradeDraft
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.ImportDirectGradeFilter
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.toStringResource
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.edit_imported_grade
import teecclesia.designsystem.generated.resources.grader_notes_label
import teecclesia.designsystem.generated.resources.mark_as_absent
import teecclesia.designsystem.generated.resources.save_changes
import teecclesia.designsystem.generated.resources.student_score_label

@Composable
fun EditDirectGradeSheet(
    draft: EditDirectGradeDraft?,
    maxScore: Double,
    listener: AdminImportDirectGradesInteractionListener
) {
    BottomSheet(
        isVisible = draft != null,
        onDismiss = listener::onDismissEditSheet
    ) {
        if (draft != null) {
            EditDirectGradeSheetContent(
                draft = draft,
                maxScore = maxScore,
                listener = listener
            )
        }
    }
}

@Composable
fun EditDirectGradeSheetContent(
    draft: EditDirectGradeDraft,
    maxScore: Double,
    listener: AdminImportDirectGradesInteractionListener
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.edit_imported_grade, draft.rowNumber),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        Text(
            text = "${draft.studentName ?: draft.studentCode} (${draft.studentCode})",
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant
        )

        LabeledToggleRow(
            label = stringResource(Res.string.mark_as_absent),
            checked = draft.absent,
            onCheckedChange = listener::onEditDraftAbsentToggle
        )

        if (!draft.absent) {
            CustomTextField(
                value = draft.scoreInput,
                onValueChange = listener::onEditDraftScoreChange,
                labelText = stringResource(Res.string.student_score_label, maxScore.formatScore()),
                modifier = Modifier.fillMaxWidth()
            )
        }

        CustomTextField(
            value = draft.notes,
            onValueChange = listener::onEditDraftNotesChange,
            labelText = stringResource(Res.string.grader_notes_label),
            modifier = Modifier.fillMaxWidth()
        )

        draft.validationError?.let { error ->
            val errorText = if (error == DirectGradeValidationError.SCORE_OUT_OF_RANGE) {
                stringResource(error.toStringResource(), maxScore.formatScore())
            } else {
                stringResource(error.toStringResource())
            }
            Text(
                text = errorText,
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Large,
                text = stringResource(Res.string.cancel),
                onClick = listener::onDismissEditSheet,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Large,
                text = stringResource(Res.string.save_changes),
                state = if (draft.validationError == null) AppButtonState.Enabled else AppButtonState.Disabled,
                onClick = listener::onSaveEditSheet,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun EditDirectGradeSheetContentPreview() {
    Theme {
        EditDirectGradeSheetContent(
            draft = EditDirectGradeDraft(
                rowNumber = 2,
                studentName = "كيرلس مجدي",
                studentCode = "STD001",
                scoreInput = "18.5",
                absent = false,
                notes = "",
                validationError = null
            ),
            maxScore = 20.0,
            listener = object : AdminImportDirectGradesInteractionListener {
                override fun onClickBack() = Unit
                override fun onClickDownloadTemplate() = Unit
                override fun onClickSelectExcelFile() = Unit
                override fun onSelectFilter(filter: ImportDirectGradeFilter) = Unit
                override fun onClickEditItem(item: ParsedDirectGradeImportItem) = Unit
                override fun onClickRemoveItem(item: ParsedDirectGradeImportItem) = Unit
                override fun onClickExcludeInvalidRows() = Unit
                override fun onClickSaveGrades() = Unit
                override fun onDismissEditSheet() = Unit
                override fun onSaveEditSheet() = Unit
                override fun onEditDraftScoreChange(value: String) = Unit
                override fun onEditDraftAbsentToggle(absent: Boolean) = Unit
                override fun onEditDraftNotesChange(value: String) = Unit
            }
        )
    }
}
