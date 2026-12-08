package com.teEcclesia.exams.presentation.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_window
import teecclesia.designsystem.generated.resources.ic_clock

@Composable
fun ExamSummaryCard(
    title: String,
    description: String?,
    startAt: LocalDateTime,
    endAt: LocalDateTime,
    statusText: String,
    statusColor: Color,
    modifier: Modifier = Modifier,
    metadataContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    actionContent: (@Composable () -> Unit)? = null
) {
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Theme.colorScheme.surface)
        .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    val cardModifier = if (onClick != null) {
        baseModifier.clickableNoRipple(onClick = onClick)
    } else {
        baseModifier
    }

    Column(
        modifier = cardModifier.padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = statusText,
                    style = Theme.typography.labelSmall,
                    color = statusColor
                )
            }
        }

        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(Res.drawable.ic_clock),
                contentDescription = null,
                tint = Theme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(Res.string.exam_window, startAt.format(), endAt.format()),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        if (metadataContent != null) {
            Spacer(modifier = Modifier.height(10.dp))
            metadataContent()
        }

        if (actionContent != null) {
            Spacer(modifier = Modifier.height(12.dp))
            actionContent()
        }
    }
}

@Preview
@Composable
private fun ExamSummaryCardPreview() {
    Theme {
        ExamSummaryCard(
            title = "امتحان الطقس",
            description = "امتحان نصف العام الدراسي",
            startAt = LocalDateTime(LocalDate(2026, 11, 18), LocalTime(10, 0)),
            endAt = LocalDateTime(LocalDate(2026, 11, 18), LocalTime(12, 0)),
            statusText = "متاح الآن",
            statusColor = Theme.colorScheme.primary
        )
    }
}
