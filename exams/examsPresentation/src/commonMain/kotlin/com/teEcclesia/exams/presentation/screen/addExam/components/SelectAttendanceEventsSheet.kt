package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.menu.DropdownMenu
import com.teEcclesia.designsystem.components.menu.DropdownMenuItem
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.AdminExamAttendanceEvent
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.exam_all_services
import teecclesia.designsystem.generated.resources.exam_from_date
import teecclesia.designsystem.generated.resources.exam_search_events_hint
import teecclesia.designsystem.generated.resources.exam_select_attendance_events
import teecclesia.designsystem.generated.resources.exam_to_date
import teecclesia.designsystem.generated.resources.exam_unnamed_event
import teecclesia.designsystem.generated.resources.failed_to_load_events
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.no_events_found

@Composable
fun SelectAttendanceEventsSheet(
    isVisible: Boolean,
    searchQuery: String,
    availableServices: List<ChurchService>,
    selectedService: ChurchService?,
    isServiceDropdownExpanded: Boolean,
    fromDate: LocalDate?,
    toDate: LocalDate?,
    availableEvents: List<ServiceEventSearchItem>,
    selectedEvents: List<AdminExamAttendanceEvent>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleServiceDropdown: () -> Unit,
    onDismissServiceDropdown: () -> Unit,
    onSelectService: (ChurchService?) -> Unit,
    onClickFromDate: () -> Unit,
    onClearFromDate: () -> Unit,
    onClickToDate: () -> Unit,
    onClearToDate: () -> Unit,
    onToggleEvent: (ServiceEventSearchItem) -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        SelectAttendanceEventsSheetContent(
            searchQuery = searchQuery,
            availableServices = availableServices,
            selectedService = selectedService,
            isServiceDropdownExpanded = isServiceDropdownExpanded,
            fromDate = fromDate,
            toDate = toDate,
            availableEvents = availableEvents,
            selectedEvents = selectedEvents,
            isLoading = isLoading,
            isError = isError,
            isLoadingMore = isLoadingMore,
            onSearchQueryChange = onSearchQueryChange,
            onToggleServiceDropdown = onToggleServiceDropdown,
            onDismissServiceDropdown = onDismissServiceDropdown,
            onSelectService = onSelectService,
            onClickFromDate = onClickFromDate,
            onClearFromDate = onClearFromDate,
            onClickToDate = onClickToDate,
            onClearToDate = onClearToDate,
            onToggleEvent = onToggleEvent,
            onDismiss = onDismiss,
            onLoadMore = onLoadMore,
            onRetry = onRetry
        )
    }
}

@Composable
fun SelectAttendanceEventsSheetContent(
    searchQuery: String,
    availableServices: List<ChurchService>,
    selectedService: ChurchService?,
    isServiceDropdownExpanded: Boolean,
    fromDate: LocalDate?,
    toDate: LocalDate?,
    availableEvents: List<ServiceEventSearchItem>,
    selectedEvents: List<AdminExamAttendanceEvent>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleServiceDropdown: () -> Unit,
    onDismissServiceDropdown: () -> Unit,
    onSelectService: (ChurchService?) -> Unit,
    onClickFromDate: () -> Unit,
    onClearFromDate: () -> Unit,
    onClickToDate: () -> Unit,
    onClearToDate: () -> Unit,
    onToggleEvent: (ServiceEventSearchItem) -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = availableEvents,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.exam_select_attendance_events),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        CustomTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            labelText = stringResource(Res.string.exam_search_events_hint),
            trailingIcon = painterResource(Res.drawable.ic_search),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleServiceDropdown),
                shape = RoundedCornerShape(12.dp),
                color = Theme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedService?.name ?: stringResource(Res.string.exam_all_services),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onSurface
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }

            DropdownMenu(
                expanded = isServiceDropdownExpanded,
                onDismissRequest = onDismissServiceDropdown,
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(Res.string.exam_all_services),
                            style = Theme.typography.bodyMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    },
                    onClick = { onSelectService(null) }
                )
                availableServices.forEach { service ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = service.name,
                                style = Theme.typography.bodyMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        },
                        onClick = { onSelectService(service) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DateFilterChipBox(
                label = fromDate?.format() ?: stringResource(Res.string.exam_from_date),
                hasValue = fromDate != null,
                onClick = onClickFromDate,
                onClear = onClearFromDate,
                modifier = Modifier.weight(1f)
            )
            DateFilterChipBox(
                label = toDate?.format() ?: stringResource(Res.string.exam_to_date),
                hasValue = toDate != null,
                onClick = onClickToDate,
                onClear = onClearToDate,
                modifier = Modifier.weight(1f)
            )
        }

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = availableEvents.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_load_events),
            onRetry = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (availableEvents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_events_found),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = availableEvents,
                        key = { it.id }
                    ) { event ->
                        val isSelected = selectedEvents.any { it.id == event.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Theme.colorScheme.surfaceVariant else Theme.colorScheme.surface
                                )
                                .clickableNoRipple { onToggleEvent(event) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleEvent(event) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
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
                                    style = Theme.typography.bodyLarge,
                                    color = Theme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${event.eventDate.format()} • ${event.startTime.format()} - ${event.endTime.format()}",
                                    style = Theme.typography.labelSmall,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (isLoadingMore) {
                        item(key = "loading_more_attendance_events") {
                            ExamsLoadingMoreItem()
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        AppButton(
            type = AppButtonType.Primary,
            text = stringResource(Res.string.confirm),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DateFilterChipBox(
    label: String,
    hasValue: Boolean,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Theme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = Theme.typography.labelMedium,
                color = if (hasValue) Theme.colorScheme.onSurface else Theme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            if (hasValue) {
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
private fun SelectAttendanceEventsSheetContentPreview() {
    Theme {
        SelectAttendanceEventsSheetContent(
            searchQuery = "",
            availableServices = emptyList(),
            selectedService = null,
            isServiceDropdownExpanded = false,
            fromDate = null,
            toDate = null,
            availableEvents = listOf(
                ServiceEventSearchItem(
                    id = 1L,
                    serviceId = 2L,
                    serviceName = "Tasbeha",
                    name = "Friday Night",
                    eventDate = LocalDate(2026, 12, 4),
                    startTime = LocalTime(19, 0),
                    endTime = LocalTime(21, 0),
                    attendeeCount = 45L
                )
            ),
            selectedEvents = emptyList(),
            isLoading = false,
            isError = false,
            isLoadingMore = false,
            onSearchQueryChange = {},
            onToggleServiceDropdown = {},
            onDismissServiceDropdown = {},
            onSelectService = {},
            onClickFromDate = {},
            onClearFromDate = {},
            onClickToDate = {},
            onClearToDate = {},
            onToggleEvent = {},
            onDismiss = {},
            onLoadMore = {},
            onRetry = {}
        )
    }
}
