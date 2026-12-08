package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.exams.domain.model.AdminBlockedUser
import com.teEcclesia.exams.domain.model.AdminExamAttendanceEvent
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_access_and_blocking
import teecclesia.designsystem.generated.resources.exam_attendance_block_title
import teecclesia.designsystem.generated.resources.exam_attendance_events_count
import teecclesia.designsystem.generated.resources.exam_blocked_users_count
import teecclesia.designsystem.generated.resources.exam_blocked_users_title
import teecclesia.designsystem.generated.resources.exam_min_attendance_percentage_label
import teecclesia.designsystem.generated.resources.exam_select_attendance_events
import teecclesia.designsystem.generated.resources.exam_select_blocked_users
import teecclesia.designsystem.generated.resources.exam_unnamed_event
import teecclesia.designsystem.generated.resources.ic_close

@Composable
fun ExamBlockingSection(
    blockedUsers: List<AdminBlockedUser>,
    minAttendancePercentageText: String,
    selectedAttendanceEvents: List<AdminExamAttendanceEvent>,
    attendanceValidationError: StringResource?,
    onClickSelectBlockedUsers: () -> Unit,
    onRemoveBlockedUser: (AdminBlockedUser) -> Unit,
    onMinAttendancePercentageChange: (String) -> Unit,
    onClickSelectAttendanceEvents: () -> Unit,
    onRemoveAttendanceEvent: (AdminExamAttendanceEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Theme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(Res.string.exam_access_and_blocking),
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground
            )

            Text(
                text = stringResource(Res.string.exam_blocked_users_title),
                style = Theme.typography.labelLarge,
                color = Theme.colorScheme.onSurfaceVariant
            )

            AppButton(
                type = AppButtonType.Secondary,
                text = if (blockedUsers.isEmpty()) {
                    stringResource(Res.string.exam_select_blocked_users)
                } else {
                    stringResource(Res.string.exam_blocked_users_count, blockedUsers.size)
                },
                onClick = onClickSelectBlockedUsers,
                modifier = Modifier.fillMaxWidth()
            )

            if (blockedUsers.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    blockedUsers.forEach { user ->
                        BlockedUserRow(
                            user = user,
                            onRemove = { onRemoveBlockedUser(user) }
                        )
                    }
                }
            }

            HorizontalDivider(color = Theme.colorScheme.outlineVariant)

            Text(
                text = stringResource(Res.string.exam_attendance_block_title),
                style = Theme.typography.labelLarge,
                color = Theme.colorScheme.onSurfaceVariant
            )

            CustomTextField(
                value = minAttendancePercentageText,
                onValueChange = onMinAttendancePercentageChange,
                labelText = stringResource(Res.string.exam_min_attendance_percentage_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            AppButton(
                type = AppButtonType.Secondary,
                text = if (selectedAttendanceEvents.isEmpty()) {
                    stringResource(Res.string.exam_select_attendance_events)
                } else {
                    stringResource(Res.string.exam_attendance_events_count, selectedAttendanceEvents.size)
                },
                onClick = onClickSelectAttendanceEvents,
                modifier = Modifier.fillMaxWidth()
            )

            if (attendanceValidationError != null) {
                Text(
                    text = stringResource(attendanceValidationError),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.error
                )
            }

            if (selectedAttendanceEvents.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedAttendanceEvents.forEach { event ->
                        SelectedAttendanceEventRow(
                            event = event,
                            onRemove = { onRemoveAttendanceEvent(event) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedUserRow(
    user: AdminBlockedUser,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Theme.colorScheme.surface,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurface
                )
                val subtitle = listOfNotNull(
                    user.code,
                    user.deaconsSchoolLevelName,
                    user.deaconsSchoolYearName
                ).joinToString(" • ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painter = painterResource(Res.drawable.ic_close),
                    contentDescription = null,
                    tint = Theme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SelectedAttendanceEventRow(
    event: AdminExamAttendanceEvent,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Theme.colorScheme.surface,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ExamTagBadge(
                    text = event.serviceName,
                    color = Theme.colorScheme.primary
                )
                Text(
                    text = event.name ?: stringResource(Res.string.exam_unnamed_event),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurface
                )
                Text(
                    text = "${event.eventDate.format()} • ${event.startTime.format()} - ${event.endTime.format()}",
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painter = painterResource(Res.drawable.ic_close),
                    contentDescription = null,
                    tint = Theme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun ExamBlockingSectionPreview() {
    Theme {
        ExamBlockingSection(
            blockedUsers = listOf(
                AdminBlockedUser(
                    id = "1",
                    name = "Mina George",
                    code = "D-1024",
                    imageUrl = null,
                    deaconsSchoolLevelName = "Level 1",
                    deaconsSchoolYearName = "Year 1"
                )
            ),
            minAttendancePercentageText = "75",
            selectedAttendanceEvents = listOf(
                AdminExamAttendanceEvent(
                    id = 10L,
                    serviceId = 2L,
                    serviceName = "Tasbeha",
                    name = "Friday Tasbeha",
                    eventDate = LocalDate(2026, 12, 4),
                    startTime = LocalTime(19, 0),
                    endTime = LocalTime(21, 0)
                )
            ),
            attendanceValidationError = null,
            onClickSelectBlockedUsers = {},
            onRemoveBlockedUser = {},
            onMinAttendancePercentageChange = {},
            onClickSelectAttendanceEvents = {},
            onRemoveAttendanceEvent = {}
        )
    }
}
