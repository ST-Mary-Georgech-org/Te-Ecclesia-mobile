package com.teEcclesia.notifications.presentation.screen.scheduledList

import androidx.compose.runtime.Composable
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.notifications.domain.model.ScheduledNotificationSummary
import com.teEcclesia.notifications.presentation.screen.adminSend.toRoleDisplayTitle
import com.teEcclesia.notifications.presentation.screen.adminSend.toShortDisplayTitle
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.recurrence_summary_daily
import teecclesia.designsystem.generated.resources.recurrence_summary_hourly
import teecclesia.designsystem.generated.resources.recurrence_summary_monthly
import teecclesia.designsystem.generated.resources.recurrence_summary_weekly
import teecclesia.designsystem.generated.resources.scheduled_target_specific_users

data class ScheduledNotificationsUiState(
    val items: List<ScheduledNotificationSummary> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false,
    val togglingIds: Set<Long> = emptySet(),
    val pendingDeleteItem: ScheduledNotificationSummary? = null,
    val isDeleting: Boolean = false
)

@Composable
fun ScheduledNotificationSummary.toRecurrenceSummaryText(): String {
    val timeFormatted = sendTime.format()
    return when (recurrenceType) {
        NotificationRecurrenceType.HOURLY -> stringResource(
            Res.string.recurrence_summary_hourly,
            intervalValue,
            timeFormatted
        )
        NotificationRecurrenceType.DAILY -> stringResource(
            Res.string.recurrence_summary_daily,
            intervalValue,
            timeFormatted
        )
        NotificationRecurrenceType.WEEKLY -> {
            val daysLabel = daysOfWeek.map { stringResource(it.toShortDisplayTitle()) }.joinToString(", ")
            stringResource(Res.string.recurrence_summary_weekly, daysLabel, timeFormatted)
        }
        NotificationRecurrenceType.MONTHLY -> {
            val daysLabel = daysOfMonth.sorted().joinToString(", ")
            stringResource(Res.string.recurrence_summary_monthly, daysLabel, timeFormatted)
        }
    }
}

@Composable
fun ScheduledNotificationSummary.toTargetSummaryText(): String {
    if (targetUserCount > 0) {
        return stringResource(Res.string.scheduled_target_specific_users, targetUserCount)
    }
    val roleLabel = stringResource(targetRole.toRoleDisplayTitle())
    return if (educationalStageName != null) {
        "$roleLabel • $educationalStageName"
    } else {
        roleLabel
    }
}
