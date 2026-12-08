package com.teEcclesia.notifications.presentation.screen.adminSend.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.recurrence_select_days_of_month

@Composable
fun DaysOfMonthPickerSheet(
    isVisible: Boolean,
    selectedDays: Set<Int>,
    onToggleDay: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        DaysOfMonthPickerSheetContent(
            selectedDays = selectedDays,
            onToggleDay = onToggleDay,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun DaysOfMonthPickerSheetContent(
    selectedDays: Set<Int>,
    onToggleDay: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val allDays = (1..31).toList()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.recurrence_select_days_of_month),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(allDays, key = { it }) { day ->
                val isSelected = day in selectedDays
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.surfaceContainerHighest
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onToggleDay(day) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.toString(),
                        style = Theme.typography.labelLarge,
                        color = if (isSelected) Theme.colorScheme.onPrimary else Theme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppButton(
            type = AppButtonType.Primary,
            text = stringResource(Res.string.confirm),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun DaysOfMonthPickerSheetContentPreview() {
    Theme {
        DaysOfMonthPickerSheetContent(
            selectedDays = setOf(1, 15, 28),
            onToggleDay = {},
            onDismiss = {}
        )
    }
}
