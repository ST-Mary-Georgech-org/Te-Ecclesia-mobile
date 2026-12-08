package com.teEcclesia.exams.presentation.screen.myExams.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.pending_exam_submission_message
import teecclesia.designsystem.generated.resources.pending_exam_submission_title
import teecclesia.designsystem.generated.resources.retry_submit_exam
import teecclesia.designsystem.generated.resources.retrying_submit_exam

@Composable
fun PendingExamSubmissionBanner(
    examTitle: String,
    isRetrying: Boolean,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.errorContainer.copy(alpha = 0.25f))
            .border(1.dp, Theme.colorScheme.error, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.pending_exam_submission_title),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.error
        )
        Text(
            text = stringResource(Res.string.pending_exam_submission_message, examTitle),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onBackground
        )
        AppButton(
            text = stringResource(
                if (isRetrying) Res.string.retrying_submit_exam else Res.string.retry_submit_exam
            ),
            onClick = onRetryClick,
            type = AppButtonType.Primary,
            state = if (isRetrying) AppButtonState.Loading else AppButtonState.Enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun PendingExamSubmissionBannerPreview() {
    Theme {
        PendingExamSubmissionBanner(
            examTitle = "Coptic Midterm",
            isRetrying = false,
            onRetryClick = {}
        )
    }
}
