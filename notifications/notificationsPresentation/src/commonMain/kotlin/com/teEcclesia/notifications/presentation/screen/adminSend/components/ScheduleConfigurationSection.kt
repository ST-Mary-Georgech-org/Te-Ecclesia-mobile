package com.teEcclesia.notifications.presentation.screen.adminSend.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.asString
import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.notifications.presentation.screen.adminSend.AdminSendNotificationUiState
import com.teEcclesia.notifications.presentation.screen.adminSend.toDisplayTitle
import com.teEcclesia.notifications.presentation.screen.adminSend.toShortDisplayTitle
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_calendar
import teecclesia.designsystem.generated.resources.ic_clock
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.recurrence_active_label
import teecclesia.designsystem.generated.resources.recurrence_end_date_optional
import teecclesia.designsystem.generated.resources.recurrence_every_days_label
import teecclesia.designsystem.generated.resources.recurrence_every_hours_label
import teecclesia.designsystem.generated.resources.recurrence_select_days_of_month
import teecclesia.designsystem.generated.resources.recurrence_select_days_of_week
import teecclesia.designsystem.generated.resources.recurrence_send_time_label
import teecclesia.designsystem.generated.resources.recurrence_start_date_optional
import teecclesia.designsystem.generated.resources.recurrence_type_label
import teecclesia.designsystem.generated.resources.scheduled_notification_name_label

@Composable
fun ScheduleConfigurationSection(
    state: AdminSendNotificationUiState,
    onScheduleNameChanged: (String) -> Unit,
    onRecurrenceTypeSelected: (NotificationRecurrenceType) -> Unit,
    onIntervalChanged: (String) -> Unit,
    onClickSendTime: () -> Unit,
    onToggleDayOfWeek: (DayOfWeek) -> Unit,
    onClickSelectDaysOfMonth: () -> Unit,
    onClickStartDate: () -> Unit,
    onClearStartDate: () -> Unit,
    onClickEndDate: () -> Unit,
    onClearEndDate: () -> Unit,
    onToggleScheduleActive: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CustomTextField(
            value = state.scheduleName,
            onValueChange = onScheduleNameChanged,
            labelText = stringResource(Res.string.scheduled_notification_name_label),
            errorText = state.scheduleNameError?.asString(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Text(
            text = stringResource(Res.string.recurrence_type_label),
            style = Theme.typography.labelLarge,
            color = Theme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NotificationRecurrenceType.entries.forEach { type ->
                val isSelected = state.recurrenceType == type
                FilterChip(
                    selected = isSelected,
                    onClick = { onRecurrenceTypeSelected(type) },
                    label = {
                        Text(
                            text = stringResource(type.toDisplayTitle()),
                            style = Theme.typography.labelMedium,
                            color = if (isSelected) {
                                Theme.colorScheme.onPrimaryContainer
                            } else {
                                Theme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                )
            }
        }

        when (state.recurrenceType) {
            NotificationRecurrenceType.HOURLY -> {
                CustomTextField(
                    value = state.intervalText,
                    onValueChange = onIntervalChanged,
                    labelText = stringResource(Res.string.recurrence_every_hours_label),
                    errorText = state.intervalError?.asString(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            NotificationRecurrenceType.DAILY -> {
                CustomTextField(
                    value = state.intervalText,
                    onValueChange = onIntervalChanged,
                    labelText = stringResource(Res.string.recurrence_every_days_label),
                    errorText = state.intervalError?.asString(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            NotificationRecurrenceType.WEEKLY -> {
                Text(
                    text = stringResource(Res.string.recurrence_select_days_of_week),
                    style = Theme.typography.labelMedium,
                    color = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val orderedDays = listOf(
                        DayOfWeek.SUNDAY,
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY,
                        DayOfWeek.FRIDAY,
                        DayOfWeek.SATURDAY
                    )
                    orderedDays.forEach { day ->
                        val isDaySelected = day in state.selectedDaysOfWeek
                        FilterChip(
                            selected = isDaySelected,
                            onClick = { onToggleDayOfWeek(day) },
                            label = {
                                Text(
                                    text = stringResource(day.toShortDisplayTitle()),
                                    style = Theme.typography.labelMedium,
                                    color = if (isDaySelected) {
                                        Theme.colorScheme.onPrimaryContainer
                                    } else {
                                        Theme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        )
                    }
                }
            }

            NotificationRecurrenceType.MONTHLY -> {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onClickSelectDaysOfMonth),
                    shape = RoundedCornerShape(14.dp),
                    color = Theme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.recurrence_select_days_of_month),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = state.selectedDaysOfMonth.sorted().joinToString(", ").ifEmpty { "-" },
                                style = Theme.typography.bodyLarge,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            painter = painterResource(Res.drawable.ic_calendar),
                            contentDescription = null,
                            tint = Theme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClickSendTime),
            shape = RoundedCornerShape(14.dp),
            color = Theme.colorScheme.surfaceContainerHighest,
            border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.recurrence_send_time_label),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = state.sendTime.format(),
                        style = Theme.typography.bodyLarge,
                        color = Theme.colorScheme.onSurface
                    )
                }
                Icon(
                    painter = painterResource(Res.drawable.ic_clock),
                    contentDescription = null,
                    tint = Theme.colorScheme.primary
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OptionalDateBox(
                title = stringResource(Res.string.recurrence_start_date_optional),
                value = state.startDate?.format(),
                onClick = onClickStartDate,
                onClear = onClearStartDate,
                modifier = Modifier.weight(1f)
            )
            OptionalDateBox(
                title = stringResource(Res.string.recurrence_end_date_optional),
                value = state.endDate?.format(),
                onClick = onClickEndDate,
                onClear = onClearEndDate,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.recurrence_active_label),
                style = Theme.typography.bodyLarge,
                color = Theme.colorScheme.onBackground
            )
            Switch(
                checked = state.isScheduleActive,
                onCheckedChange = onToggleScheduleActive
            )
        }

        state.scheduleError?.asString()?.let { errorText ->
            Text(
                text = errorText,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun OptionalDateBox(
    title: String,
    value: String?,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Theme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value ?: "-",
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurface
                )
            }
            if (value != null) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = null,
                        tint = Theme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ScheduleConfigurationSectionPreview() {
    Theme {
        ScheduleConfigurationSection(
            state = AdminSendNotificationUiState(
                scheduleName = "Weekly Liturgy Reminder",
                recurrenceType = NotificationRecurrenceType.WEEKLY,
                selectedDaysOfWeek = setOf(DayOfWeek.SUNDAY, DayOfWeek.WEDNESDAY)
            ),
            onScheduleNameChanged = {},
            onRecurrenceTypeSelected = {},
            onIntervalChanged = {},
            onClickSendTime = {},
            onToggleDayOfWeek = {},
            onClickSelectDaysOfMonth = {},
            onClickStartDate = {},
            onClearStartDate = {},
            onClickEndDate = {},
            onClearEndDate = {},
            onToggleScheduleActive = {}
        )
    }
}
