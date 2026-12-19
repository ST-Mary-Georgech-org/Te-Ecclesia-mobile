package com.teEcclesia.exams.presentation.screen.adminImportManualGrades.components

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
import com.teEcclesia.exams.domain.model.ManualGradingExportScope
import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
import com.teEcclesia.exams.domain.validation.DirectGradeValidationError
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.toStringResource
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.AdminImportManualGradesInteractionListener
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.EditManualGradeDraft
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.ImportManualGradeFilter
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.edit_imported_grade
import teecclesia.designsystem.generated.resources.grader_notes_label
import teecclesia.designsystem.generated.resources.save_changes
import teecclesia.designsystem.generated.resources.student_score_label

@Composable
fun EditManualGradeSheet(
    draft: EditManualGradeDraft?,
    listener: AdminImportManualGradesInteractionListener
) {
    BottomSheet(
        isVisible = draft != null,
        onDismiss = listener::onDismissEditSheet
    ) {
        if (draft != null) {
            EditManualGradeSheetContent(
                draft = draft,
                listener = listener
            )
        }
    }
}

@Composable
fun EditManualGradeSheetContent(
    draft: EditManualGradeDraft,
    listener: AdminImportManualGradesInteractionListener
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

        val subtitle = listOfNotNull(draft.studentName, draft.studentCode).joinToString(" • ")
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        CustomTextField(
            value = draft.scoreInput,
            onValueChange = listener::onEditDraftScoreChange,
            labelText = stringResource(Res.string.student_score_label, draft.maxPoints.formatScore()),
            modifier = Modifier.fillMaxWidth()
        )

        CustomTextField(
            value = draft.feedbackInput,
            onValueChange = listener::onEditDraftFeedbackChange,
            labelText = stringResource(Res.string.grader_notes_label),
            modifier = Modifier.fillMaxWidth()
        )

        draft.validationError?.let { error ->
            val errorText = if (error == DirectGradeValidationError.SCORE_OUT_OF_RANGE) {
                stringResource(error.toStringResource(), draft.maxPoints.formatScore())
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
private fun EditManualGradeSheetContentPreview() {
    Theme {
        EditManualGradeSheetContent(
            draft = EditManualGradeDraft(
                rowNumber = 2,
                answerId = 105L,
                studentName = "مينا جورج",
                studentCode = "A00001234",
                questionOrder = 3,
                maxPoints = 10.0,
                scoreInput = "8.5",
                feedbackInput = "",
                validationError = null
            ),
            listener = object : AdminImportManualGradesInteractionListener {
                override fun onClickBack() = Unit
                override fun onSelectExportScope(scope: ManualGradingExportScope) = Unit
                override fun onToggleHideStudentIdentity(hide: Boolean) = Unit
                override fun onClickExportSheet() = Unit
                override fun onClickSelectExcelFile() = Unit
                override fun onSelectFilter(filter: ImportManualGradeFilter) = Unit
                override fun onClickEditItem(item: ParsedManualGradeImportItem) = Unit
                override fun onClickRemoveItem(item: ParsedManualGradeImportItem) = Unit
                override fun onClickExcludeInvalidRows() = Unit
                override fun onClickSaveGrades() = Unit
                override fun onDismissEditSheet() = Unit
                override fun onSaveEditSheet() = Unit
                override fun onEditDraftScoreChange(value: String) = Unit
                override fun onEditDraftFeedbackChange(value: String) = Unit
                override fun onClickOpenFile(url: String, mimeType: String?) = Unit
                override fun onDismissZoomImage() = Unit
                override fun onDismissPdfViewer() = Unit
                override fun onRetryLoadPdf() = Unit
                override fun onAudioPlaybackError(throwable: Throwable) = Unit
            }
        )
    }
}
