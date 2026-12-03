package com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.edit_max_score_message
import teecclesia.designsystem.generated.resources.edit_max_score_title
import teecclesia.designsystem.generated.resources.error_exam_score_invalid
import teecclesia.designsystem.generated.resources.new_max_score_label

@Composable
fun EditAttemptMaxScoreDialog(
    isVisible: Boolean,
    maxScoreText: String,
    isError: Boolean,
    isSaving: Boolean,
    isConfirmEnabled: Boolean,
    onMaxScoreChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
            EditAttemptMaxScoreDialogContent(
                maxScoreText = maxScoreText,
                isError = isError,
                isSaving = isSaving,
                isConfirmEnabled = isConfirmEnabled,
                onMaxScoreChange = onMaxScoreChange,
                onConfirm = onConfirm,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
fun EditAttemptMaxScoreDialogContent(
    maxScoreText: String,
    isError: Boolean,
    isSaving: Boolean,
    isConfirmEnabled: Boolean,
    onMaxScoreChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface),
        color = Theme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.edit_max_score_title),
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground
            )

            Text(
                text = stringResource(Res.string.edit_max_score_message),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurfaceVariant
            )

            CustomTextField(
                value = maxScoreText,
                onValueChange = onMaxScoreChange,
                labelText = stringResource(Res.string.new_max_score_label),
                errorText = if (isError) stringResource(Res.string.error_exam_score_invalid) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    text = stringResource(Res.string.cancel),
                    onClick = onDismiss,
                    state = if (isSaving) AppButtonState.Disabled else AppButtonState.Enabled,
                    modifier = Modifier.weight(1f)
                )

                AppButton(
                    type = AppButtonType.Primary,
                    text = stringResource(Res.string.confirm),
                    onClick = onConfirm,
                    state = when {
                        isSaving -> AppButtonState.Loading
                        !isConfirmEnabled -> AppButtonState.Disabled
                        else -> AppButtonState.Enabled
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview
@Composable
private fun EditAttemptMaxScoreDialogPreview() {
    Theme {
        EditAttemptMaxScoreDialogContent(
            maxScoreText = "22",
            isError = false,
            isSaving = false,
            isConfirmEnabled = true,
            onMaxScoreChange = {},
            onConfirm = {},
            onDismiss = {}
        )
    }
}
