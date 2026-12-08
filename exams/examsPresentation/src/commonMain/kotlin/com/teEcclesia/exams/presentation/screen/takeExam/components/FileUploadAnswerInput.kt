package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.formatFileSize
import com.teEcclesia.exams.presentation.screen.takeExam.StudentQuestionAnswerState
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.open_file
import teecclesia.designsystem.generated.resources.remove_file
import teecclesia.designsystem.generated.resources.replace_file
import teecclesia.designsystem.generated.resources.take_photo
import teecclesia.designsystem.generated.resources.upload_file_button
import teecclesia.designsystem.generated.resources.uploading_media

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FileUploadAnswerInput(
    answerState: StudentQuestionAnswerState,
    allowedFileTypes: String?,
    isCameraSupported: Boolean,
    onPickFile: () -> Unit,
    onCapturePhoto: () -> Unit,
    onPreviewFile: () -> Unit,
    onRemoveFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allowCamera = isCameraSupported && !allowedFileTypes.equals("PDF", ignoreCase = true)
    var isReplaceSheetVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!answerState.uploadedFileName.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.surfaceVariant)
                    .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sizeLabel = answerState.uploadedFileSizeBytes?.let { formatFileSize(it) }.orEmpty()
                Text(
                    text = listOfNotNull(answerState.uploadedFileName, sizeLabel.ifBlank { null })
                        .joinToString(" • "),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        type = AppButtonType.Primary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.open_file),
                        onClick = onPreviewFile
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.replace_file),
                        state = if (answerState.isUploading) AppButtonState.Loading else AppButtonState.Enabled,
                        onClick = {
                            if (allowCamera) {
                                isReplaceSheetVisible = true
                            } else {
                                onPickFile()
                            }
                        }
                    )
                    AppButton(
                        type = AppButtonType.Error,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.remove_file),
                        onClick = onRemoveFile
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(
                        if (answerState.isUploading) Res.string.uploading_media else Res.string.upload_file_button
                    ),
                    state = if (answerState.isUploading) AppButtonState.Loading else AppButtonState.Enabled,
                    onClick = onPickFile,
                    modifier = Modifier.weight(1f)
                )

                if (allowCamera) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.take_photo),
                        state = if (answerState.isUploading) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = onCapturePhoto,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    BottomSheet(
        isVisible = isReplaceSheetVisible,
        onDismiss = { isReplaceSheetVisible = false }
    ) {
        ReplaceMediaSourceSheetContent(
            onChooseFile = {
                isReplaceSheetVisible = false
                onPickFile()
            },
            onTakePhoto = {
                isReplaceSheetVisible = false
                onCapturePhoto()
            }
        )
    }
}

@Composable
private fun ReplaceMediaSourceSheetContent(
    onChooseFile: () -> Unit,
    onTakePhoto: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.replace_file),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        AppButton(
            type = AppButtonType.Secondary,
            text = stringResource(Res.string.upload_file_button),
            onClick = onChooseFile,
            modifier = Modifier.fillMaxWidth()
        )

        AppButton(
            type = AppButtonType.Secondary,
            text = stringResource(Res.string.take_photo),
            onClick = onTakePhoto,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun FileUploadAnswerInputPreview() {
    Theme {
        FileUploadAnswerInput(
            answerState = StudentQuestionAnswerState(
                uploadedFileName = "صورة ملتقطة.jpg",
                uploadedFileSizeBytes = 245_760L
            ),
            allowedFileTypes = "ANY",
            isCameraSupported = true,
            onPickFile = {},
            onCapturePhoto = {},
            onPreviewFile = {},
            onRemoveFile = {}
        )
    }
}
