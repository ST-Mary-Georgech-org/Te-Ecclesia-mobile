package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.presentation.screen.adminExamInsights.toLabelResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm_publish_results
import teecclesia.designsystem.generated.resources.notify_students_publish_label
import teecclesia.designsystem.generated.resources.publish_pending_review_warning
import teecclesia.designsystem.generated.resources.publish_results_title
import teecclesia.designsystem.generated.resources.show_correct_answers_label
import teecclesia.designsystem.generated.resources.unpublish_results_action
import teecclesia.designsystem.generated.resources.visibility_mode_label

@Composable
fun PublishResultsSheet(
    isVisible: Boolean,
    examType: ExamType,
    isAlreadyPublished: Boolean,
    pendingReviewCount: Int,
    visibilityMode: ResultVisibilityMode,
    showCorrectAnswers: Boolean,
    notifyStudents: Boolean,
    isPublishing: Boolean,
    onVisibilityModeChange: (ResultVisibilityMode) -> Unit,
    onShowCorrectAnswersChange: (Boolean) -> Unit,
    onNotifyStudentsChange: (Boolean) -> Unit,
    onConfirmPublish: () -> Unit,
    onClickUnpublish: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        canSwipeToDismiss = !isPublishing
    ) {
        PublishResultsSheetContent(
            examType = examType,
            isAlreadyPublished = isAlreadyPublished,
            pendingReviewCount = pendingReviewCount,
            visibilityMode = visibilityMode,
            showCorrectAnswers = showCorrectAnswers,
            notifyStudents = notifyStudents,
            isPublishing = isPublishing,
            onVisibilityModeChange = onVisibilityModeChange,
            onShowCorrectAnswersChange = onShowCorrectAnswersChange,
            onNotifyStudentsChange = onNotifyStudentsChange,
            onConfirmPublish = onConfirmPublish,
            onClickUnpublish = onClickUnpublish
        )
    }
}

@Composable
fun PublishResultsSheetContent(
    examType: ExamType,
    isAlreadyPublished: Boolean,
    pendingReviewCount: Int,
    visibilityMode: ResultVisibilityMode,
    showCorrectAnswers: Boolean,
    notifyStudents: Boolean,
    isPublishing: Boolean,
    onVisibilityModeChange: (ResultVisibilityMode) -> Unit,
    onShowCorrectAnswersChange: (Boolean) -> Unit,
    onNotifyStudentsChange: (Boolean) -> Unit,
    onConfirmPublish: () -> Unit,
    onClickUnpublish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.publish_results_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        if (pendingReviewCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.tertiary.copy(alpha = 0.12f))
                    .border(
                        1.dp,
                        Theme.colorScheme.tertiary.copy(alpha = 0.35f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.publish_pending_review_warning, pendingReviewCount),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        if (examType == ExamType.ONLINE) {
            Text(
                text = stringResource(Res.string.visibility_mode_label),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground
            )

            ResultVisibilityMode.entries.forEach { mode ->
                val isSelected = visibilityMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) Theme.colorScheme.primary.copy(alpha = 0.08f) else Theme.colorScheme.surface
                        )
                        .border(
                            1.dp,
                            if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onVisibilityModeChange(mode) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onVisibilityModeChange(mode) }
                    )
                    Text(
                        text = stringResource(mode.toLabelResource()),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (visibilityMode == ResultVisibilityMode.QUESTIONS_AND_FEEDBACK) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onShowCorrectAnswersChange(!showCorrectAnswers) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Checkbox(
                        checked = showCorrectAnswers,
                        onCheckedChange = onShowCorrectAnswersChange
                    )
                    Text(
                        text = stringResource(Res.string.show_correct_answers_label),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNotifyStudentsChange(!notifyStudents) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Checkbox(
                checked = notifyStudents,
                onCheckedChange = onNotifyStudentsChange
            )
            Text(
                text = stringResource(Res.string.notify_students_publish_label),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
        }

        AppButton(
            type = AppButtonType.Primary,
            text = stringResource(Res.string.confirm_publish_results),
            onClick = onConfirmPublish,
            state = if (isPublishing) AppButtonState.Loading else AppButtonState.Enabled,
            modifier = Modifier.fillMaxWidth()
        )

        if (isAlreadyPublished) {
            AppButton(
                type = AppButtonType.Secondary,
                text = stringResource(Res.string.unpublish_results_action),
                onClick = onClickUnpublish,
                state = if (isPublishing) AppButtonState.Disabled else AppButtonState.Enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun PublishResultsSheetContentPreview() {
    Theme {
        PublishResultsSheetContent(
            examType = ExamType.ONLINE,
            isAlreadyPublished = true,
            pendingReviewCount = 4,
            visibilityMode = ResultVisibilityMode.QUESTIONS_AND_FEEDBACK,
            showCorrectAnswers = false,
            notifyStudents = true,
            isPublishing = false,
            onVisibilityModeChange = {},
            onShowCorrectAnswersChange = {},
            onNotifyStudentsChange = {},
            onConfirmPublish = {},
            onClickUnpublish = {}
        )
    }
}
