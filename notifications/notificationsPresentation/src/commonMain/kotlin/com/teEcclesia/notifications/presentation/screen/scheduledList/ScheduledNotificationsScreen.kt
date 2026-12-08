package com.teEcclesia.notifications.presentation.screen.scheduledList

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.shimmerEffect
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.notifications.domain.model.ScheduledNotificationSummary
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.delete_scheduled_notification_message
import teecclesia.designsystem.generated.resources.delete_scheduled_notification_title
import teecclesia.designsystem.generated.resources.failed_to_load_scheduled_notifications
import teecclesia.designsystem.generated.resources.ic_edit
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.no_scheduled_notifications
import teecclesia.designsystem.generated.resources.retry
import teecclesia.designsystem.generated.resources.scheduled_last_sent
import teecclesia.designsystem.generated.resources.scheduled_never_sent
import teecclesia.designsystem.generated.resources.scheduled_next_run
import teecclesia.designsystem.generated.resources.scheduled_no_next_run
import teecclesia.designsystem.generated.resources.scheduled_notifications_title

@Composable
fun ScheduledNotificationsScreen(
    viewModel: ScheduledNotificationsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScheduledNotificationsContent(
        state = state,
        listener = viewModel
    )
}

@Composable
private fun ScheduledNotificationsContent(
    state: ScheduledNotificationsUiState,
    listener: ScheduledNotificationsInteractionListener
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.items,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMore
    )

    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScreenHeader(
                title = stringResource(Res.string.scheduled_notifications_title),
                onClickBack = listener::onClickBack
            )

            HorizontalDivider(color = Theme.colorScheme.outlineVariant)

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .shimmerEffect()
                            )
                        }
                    }
                }

                state.isError && state.items.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.failed_to_load_scheduled_notifications),
                            style = Theme.typography.bodyLarge,
                            color = Theme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AppButton(
                            type = AppButtonType.Secondary,
                            text = stringResource(Res.string.retry),
                            onClick = listener::onRefresh
                        )
                    }
                }

                state.items.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.no_scheduled_notifications),
                            style = Theme.typography.bodyLarge,
                            color = Theme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.items,
                            key = { it.id }
                        ) { item ->
                            ScheduledNotificationCard(
                                item = item,
                                isToggling = item.id in state.togglingIds,
                                onToggleActive = { active -> listener.onToggleActive(item, active) },
                                onClickEdit = { listener.onClickEdit(item) },
                                onClickDelete = { listener.onClickDelete(item) }
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "loading_more_scheduled") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Theme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    state.pendingDeleteItem?.let { itemToDelete ->
        AlertDialog(
            onDismissRequest = listener::onDismissDeleteDialog,
            title = {
                Text(
                    text = stringResource(Res.string.delete_scheduled_notification_title),
                    style = Theme.typography.titleLarge,
                    color = Theme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(Res.string.delete_scheduled_notification_message, itemToDelete.name),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = listener::onConfirmDelete,
                    enabled = !state.isDeleting
                ) {
                    Text(
                        text = stringResource(Res.string.delete),
                        style = Theme.typography.labelLarge,
                        color = Theme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = listener::onDismissDeleteDialog) {
                    Text(
                        text = stringResource(Res.string.cancel),
                        style = Theme.typography.labelLarge,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun ScheduledNotificationCard(
    item: ScheduledNotificationSummary,
    isToggling: Boolean,
    onToggleActive: (Boolean) -> Unit,
    onClickEdit: () -> Unit,
    onClickDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Theme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = Theme.typography.titleMedium,
                        color = Theme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.toTargetSummaryText(),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.primary
                    )
                }
                Switch(
                    checked = item.active,
                    onCheckedChange = onToggleActive,
                    enabled = !isToggling
                )
            }

            Text(
                text = item.title,
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.body,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.toRecurrenceSummaryText(),
                style = Theme.typography.labelMedium,
                color = Theme.colorScheme.secondary
            )

            HorizontalDivider(color = Theme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.nextRunAt?.let {
                            stringResource(Res.string.scheduled_next_run, it.format())
                        } ?: stringResource(Res.string.scheduled_no_next_run),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = item.lastSentAt?.let {
                            stringResource(Res.string.scheduled_last_sent, it.format())
                        } ?: stringResource(Res.string.scheduled_never_sent),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onClickEdit) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_edit),
                            contentDescription = null,
                            tint = Theme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onClickDelete) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_trash),
                            contentDescription = null,
                            tint = Theme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ScheduledNotificationsContentPreview() {
    Theme {
        ScheduledNotificationsContent(
            state = ScheduledNotificationsUiState(
                isLoading = false,
                items = listOf(
                    ScheduledNotificationSummary(
                        id = 1L,
                        name = "Sunday Liturgy Reminder",
                        title = "Liturgy Tomorrow",
                        body = "Don't forget early liturgy at 8 AM.",
                        recurrenceType = NotificationRecurrenceType.WEEKLY,
                        intervalValue = 1,
                        sendTime = LocalTime(20, 0),
                        daysOfWeek = listOf(DayOfWeek.SATURDAY),
                        daysOfMonth = emptyList(),
                        startDate = null,
                        endDate = null,
                        active = true,
                        nextRunAt = LocalDateTime(LocalDate(2026, 12, 12), LocalTime(20, 0)),
                        lastSentAt = LocalDateTime(LocalDate(2026, 12, 5), LocalTime(20, 0)),
                        targetRole = null,
                        educationalStageId = null,
                        educationalStageName = null,
                        targetUserCount = 0
                    )
                )
            ),
            listener = object : ScheduledNotificationsInteractionListener {
                override fun onClickBack() = Unit
                override fun onRefresh() = Unit
                override fun onLoadMore() = Unit
                override fun onToggleActive(item: ScheduledNotificationSummary, active: Boolean) = Unit
                override fun onClickEdit(item: ScheduledNotificationSummary) = Unit
                override fun onClickDelete(item: ScheduledNotificationSummary) = Unit
                override fun onConfirmDelete() = Unit
                override fun onDismissDeleteDialog() = Unit
            }
        )
    }
}
