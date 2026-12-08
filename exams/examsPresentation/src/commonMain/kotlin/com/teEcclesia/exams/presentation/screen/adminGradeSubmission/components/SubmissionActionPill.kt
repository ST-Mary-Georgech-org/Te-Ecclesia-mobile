package com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme

@Composable
fun SubmissionActionPill(
    text: String,
    accentColor: Color,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickableNoRipple(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = accentColor
            )
        }
        Text(
            text = text,
            style = Theme.typography.labelMedium,
            color = accentColor
        )
    }
}

@Preview
@Composable
private fun SubmissionActionPillPreview() {
    Theme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SubmissionActionPill(
                text = "تعديل الدرجة الكلية",
                accentColor = Theme.colorScheme.primary,
                isLoading = false,
                onClick = {}
            )
            SubmissionActionPill(
                text = "أرشفة",
                accentColor = Theme.colorScheme.error,
                isLoading = false,
                onClick = {}
            )
        }
    }
}
