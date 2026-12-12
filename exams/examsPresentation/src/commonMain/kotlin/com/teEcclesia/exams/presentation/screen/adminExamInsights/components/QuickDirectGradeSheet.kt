package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.AttemptEntrySource
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.domain.validation.DirectGradeValidationError
import com.teEcclesia.exams.presentation.screen.adminExamInsights.toStringResource
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_to_batch_grade
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.grader_notes_label
import teecclesia.designsystem.generated.resources.mark_as_absent
import teecclesia.designsystem.generated.resources.quick_direct_grade_title
import teecclesia.designsystem.generated.resources.save_changes
import teecclesia.designsystem.generated.resources.student_score_label

@Composable
fun QuickDirectGradeSheet(
    student: GradebookStudent?,
    scoreText: String,
    absent: Boolean,
    notes: String,
    maxScore: Double,
    validationError: DirectGradeValidationError?,
    isSaving: Boolean,
    isDeleting: Boolean,
    isSaveEnabled: Boolean,
    onScoreChange: (String) -> Unit,
    onAbsentChange: (Boolean) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveNow: () -> Unit,
    onStageToBatch: () -> Unit,
    onDeleteDirectGrade: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = student != null,
        onDismiss = onDismiss,
        canSwipeToDismiss = !isSaving && !isDeleting
    ) {
        if (student != null) {
            QuickDirectGradeSheetContent(
                student = student,
                scoreText = scoreText,
                absent = absent,
                notes = notes,
                maxScore = maxScore,
                validationError = validationError,
                isSaving = isSaving,
                isDeleting = isDeleting,
                isSaveEnabled = isSaveEnabled,
                onScoreChange = onScoreChange,
                onAbsentChange = onAbsentChange,
                onNotesChange = onNotesChange,
                onSaveNow = onSaveNow,
                onStageToBatch = onStageToBatch,
                onDeleteDirectGrade = onDeleteDirectGrade
            )
        }
    }
}

@Composable
fun QuickDirectGradeSheetContent(
    student: GradebookStudent,
    scoreText: String,
    absent: Boolean,
    notes: String,
    maxScore: Double,
    validationError: DirectGradeValidationError?,
    isSaving: Boolean,
    isDeleting: Boolean,
    isSaveEnabled: Boolean,
    onScoreChange: (String) -> Unit,
    onAbsentChange: (Boolean) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveNow: () -> Unit,
    onStageToBatch: () -> Unit,
    onDeleteDirectGrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.quick_direct_grade_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = student.studentName,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.primary
            )
            val meta = listOfNotNull(
                student.studentCode?.takeIf { it.isNotBlank() },
                student.deaconsYearName?.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
        }

        LabeledToggleRow(
            label = stringResource(Res.string.mark_as_absent),
            checked = absent,
            onCheckedChange = onAbsentChange
        )

        if (!absent) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CustomTextField(
                    value = scoreText,
                    onValueChange = onScoreChange,
                    labelText = stringResource(Res.string.student_score_label, maxScore.formatScore()),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    val errorMsg = if (validationError == DirectGradeValidationError.SCORE_OUT_OF_RANGE) {
                        stringResource(validationError.toStringResource(), maxScore.formatScore())
                    } else {
                        stringResource(validationError.toStringResource())
                    }
                    Text(
                        text = errorMsg,
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                }
            }
        }

        CustomTextField(
            value = notes,
            onValueChange = onNotesChange,
            labelText = stringResource(Res.string.grader_notes_label),
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                text = stringResource(Res.string.add_to_batch_grade),
                onClick = onStageToBatch,
                state = if (isSaveEnabled) AppButtonState.Enabled else AppButtonState.Disabled,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                text = stringResource(Res.string.save_changes),
                onClick = onSaveNow,
                state = when {
                    isSaving -> AppButtonState.Loading
                    isSaveEnabled -> AppButtonState.Enabled
                    else -> AppButtonState.Disabled
                },
                modifier = Modifier.weight(1f)
            )
        }

        if (student.entrySource == AttemptEntrySource.DIRECT_GRADE) {
            AppButton(
                type = AppButtonType.Secondary,
                text = stringResource(Res.string.delete),
                onClick = onDeleteDirectGrade,
                state = if (isDeleting) AppButtonState.Loading else AppButtonState.Enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun QuickDirectGradeSheetContentPreview() {
    Theme {
        QuickDirectGradeSheetContent(
            student = GradebookStudent(
                studentId = "1",
                studentName = "كيرلس مجدي",
                studentCode = "DS-204",
                deaconsYearName = "السنة الثانية",
                status = GradebookStudentStatus.NOT_SUBMITTED,
                attemptId = null,
                entrySource = null,
                score = null,
                maxScore = 20.0,
                percentage = null,
                passed = null,
                graderNotes = null,
                submittedAt = null,
                gradedAt = null,
                gradedByName = null,
                examResourceUrl = null,
                resourceLinkOpenedAt = null,
                resourceLinkCopiedAt = null
            ),
            scoreText = "18",
            absent = false,
            notes = "",
            maxScore = 20.0,
            validationError = null,
            isSaving = false,
            isDeleting = false,
            isSaveEnabled = true,
            onScoreChange = {},
            onAbsentChange = {},
            onNotesChange = {},
            onSaveNow = {},
            onStageToBatch = {},
            onDeleteDirectGrade = {}
        )
    }
}
