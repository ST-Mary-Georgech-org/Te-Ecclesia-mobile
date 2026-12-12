package com.teEcclesia.identity.presentation.screen.attendance.export.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.Button
import com.teEcclesia.designsystem.components.button.TextButton
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.TextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.Preview
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.identity.presentation.screen.attendance.export.ExportDatePickerTarget
import com.teEcclesia.lookups.domain.model.LookupResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.attendance_export_all_services
import teecclesia.designsystem.generated.resources.attendance_export_clear
import teecclesia.designsystem.generated.resources.attendance_export_done
import teecclesia.designsystem.generated.resources.attendance_export_event_attendees_count
import teecclesia.designsystem.generated.resources.attendance_export_from_date
import teecclesia.designsystem.generated.resources.attendance_export_no_events_found
import teecclesia.designsystem.generated.resources.attendance_export_search_events_hint
import teecclesia.designsystem.generated.resources.attendance_export_select_events
import teecclesia.designsystem.generated.resources.attendance_export_select_service
import teecclesia.designsystem.generated.resources.attendance_export_select_stages
import teecclesia.designsystem.generated.resources.attendance_export_to_date
import teecclesia.designsystem.generated.resources.failed_to_load_services
import teecclesia.designsystem.generated.resources.failed_to_load_stages
import teecclesia.designsystem.generated.resources.failed_to_search_events
import teecclesia.designsystem.generated.resources.no_services_found

@Composable
fun ServicePickerSheet(
    isVisible: Boolean,
    services: List<ChurchService>,
    selectedServiceId: Long?,
    isLoading: Boolean,
    isPagingLoading: Boolean,
    isError: Boolean,
    onSelectService: (ChurchService) -> Unit,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        ServicePickerSheetContent(
            services = services,
            selectedServiceId = selectedServiceId,
            isLoading = isLoading,
            isPagingLoading = isPagingLoading,
            isError = isError,
            onSelectService = onSelectService,
            onLoadNext = onLoadNext,
            onRetry = onRetry
        )
    }
}

@Composable
fun ServicePickerSheetContent(
    services: List<ChurchService>,
    selectedServiceId: Long?,
    isLoading: Boolean,
    isPagingLoading: Boolean,
    isError: Boolean,
    onSelectService: (ChurchService) -> Unit,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Text(
            text = stringResource(Res.string.attendance_export_select_service),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = services.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_load_services),
            onRetry = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (services.isEmpty()) {
                Text(
                    text = stringResource(Res.string.no_services_found),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(services, key = { it.id }) { service ->
                        val isSelected = service.id == selectedServiceId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                Theme.colorScheme.primaryContainer
                            } else {
                                Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectService(service) }
                        ) {
                            Text(
                                text = service.name,
                                style = Theme.typography.bodyLarge,
                                color = if (isSelected) {
                                    Theme.colorScheme.onPrimaryContainer
                                } else {
                                    Theme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                            )
                        }
                    }
                    if (isPagingLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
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
                PaginationTrigger(
                    list = services,
                    listState = listState,
                    remainingItemsToLoadNextPage = 3,
                    loadNextItems = onLoadNext
                )
            }
        }
    }
}

@Composable
fun EventsPickerSheet(
    isVisible: Boolean,
    query: String,
    services: List<ChurchService>,
    filterService: ChurchService?,
    filterFromDate: LocalDate?,
    filterToDate: LocalDate?,
    events: List<ServiceEventSearchItem>,
    selectedEvents: List<ServiceEventSearchItem>,
    isLoading: Boolean,
    isPagingLoading: Boolean,
    isError: Boolean,
    onQueryChanged: (String) -> Unit,
    onSelectFilterService: (ChurchService?) -> Unit,
    onOpenDatePicker: (ExportDatePickerTarget) -> Unit,
    onClearFilterDates: () -> Unit,
    onToggleEvent: (ServiceEventSearchItem) -> Unit,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        horizontalPadding = 0.dp
    ) {
        EventsPickerSheetContent(
            query = query,
            services = services,
            filterService = filterService,
            filterFromDate = filterFromDate,
            filterToDate = filterToDate,
            events = events,
            selectedEvents = selectedEvents,
            isLoading = isLoading,
            isPagingLoading = isPagingLoading,
            isError = isError,
            onQueryChanged = onQueryChanged,
            onSelectFilterService = onSelectFilterService,
            onOpenDatePicker = onOpenDatePicker,
            onClearFilterDates = onClearFilterDates,
            onToggleEvent = onToggleEvent,
            onLoadNext = onLoadNext,
            onRetry = onRetry,
            onDone = onDismiss
        )
    }
}

@Composable
fun EventsPickerSheetContent(
    query: String,
    services: List<ChurchService>,
    filterService: ChurchService?,
    filterFromDate: LocalDate?,
    filterToDate: LocalDate?,
    events: List<ServiceEventSearchItem>,
    selectedEvents: List<ServiceEventSearchItem>,
    isLoading: Boolean,
    isPagingLoading: Boolean,
    isError: Boolean,
    onQueryChanged: (String) -> Unit,
    onSelectFilterService: (ChurchService?) -> Unit,
    onOpenDatePicker: (ExportDatePickerTarget) -> Unit,
    onClearFilterDates: () -> Unit,
    onToggleEvent: (ServiceEventSearchItem) -> Unit,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val selectedIds = selectedEvents.map { it.id }.toSet()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.attendance_export_select_events),
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground
            )
            TextButton(onClick = onDone) {
                Text(
                    text = stringResource(Res.string.attendance_export_done),
                    style = Theme.typography.labelLarge,
                    color = Theme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = query,
            onValueChange = onQueryChanged,
            placeholder = {
                Text(
                    text = stringResource(Res.string.attendance_export_search_events_hint),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterService == null,
                onClick = { onSelectFilterService(null) },
                label = {
                    Text(
                        text = stringResource(Res.string.attendance_export_all_services),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )
            services.forEach { service ->
                FilterChip(
                    selected = filterService?.id == service.id,
                    onClick = { onSelectFilterService(service) },
                    label = {
                        Text(
                            text = service.name,
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = filterFromDate != null,
                onClick = { onOpenDatePicker(ExportDatePickerTarget.EVENT_FILTER_FROM) },
                label = {
                    Text(
                        text = filterFromDate?.format()
                            ?: stringResource(Res.string.attendance_export_from_date),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )
            FilterChip(
                selected = filterToDate != null,
                onClick = { onOpenDatePicker(ExportDatePickerTarget.EVENT_FILTER_TO) },
                label = {
                    Text(
                        text = filterToDate?.format()
                            ?: stringResource(Res.string.attendance_export_to_date),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )
            if (filterFromDate != null || filterToDate != null) {
                TextButton(onClick = onClearFilterDates) {
                    Text(
                        text = stringResource(Res.string.attendance_export_clear),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = events.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_search_events),
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            if (events.isEmpty()) {
                Text(
                    text = stringResource(Res.string.attendance_export_no_events_found),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(events, key = { it.id }) { event ->
                        val isSelected = event.id in selectedIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleEvent(event) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { onToggleEvent(event) }
                                )
                                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(
                                        text = event.name?.takeIf { it.isNotBlank() } ?: event.eventDate.format(),
                                        style = Theme.typography.bodyMedium,
                                        color = Theme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val attendeesText = stringResource(
                                        Res.string.attendance_export_event_attendees_count,
                                        event.attendeeCount.toInt()
                                    )
                                    Text(
                                        text = "${event.serviceName} • ${event.eventDate.format()} • $attendeesText",
                                        style = Theme.typography.bodySmall,
                                        color = Theme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (isPagingLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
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
                PaginationTrigger(
                    list = events,
                    listState = listState,
                    remainingItemsToLoadNextPage = 3,
                    loadNextItems = onLoadNext
                )
            }
        }
    }
}

@Composable
fun MultiSelectLookupSheet(
    isVisible: Boolean,
    title: String,
    items: List<LookupResponse>,
    selectedItems: List<LookupResponse>,
    isLoading: Boolean,
    isPagingLoading: Boolean,
    isError: Boolean,
    errorMessage: String,
    onToggleItem: (LookupResponse) -> Unit,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        MultiSelectLookupSheetContent(
            title = title,
            items = items,
            selectedItems = selectedItems,
            isLoading = isLoading,
            isPagingLoading = isPagingLoading,
            isError = isError,
            errorMessage = errorMessage,
            onToggleItem = onToggleItem,
            onLoadNext = onLoadNext,
            onRetry = onRetry,
            onDone = onDismiss
        )
    }
}

@Composable
fun MultiSelectLookupSheetContent(
    title: String,
    items: List<LookupResponse>,
    selectedItems: List<LookupResponse>,
    isLoading: Boolean,
    isPagingLoading: Boolean,
    isError: Boolean,
    errorMessage: String,
    onToggleItem: (LookupResponse) -> Unit,
    onLoadNext: () -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val selectedIds = selectedItems.map { it.id }.toSet()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground
            )
            Button(onClick = onDone) {
                Text(
                    text = stringResource(Res.string.attendance_export_done),
                    style = Theme.typography.labelLarge,
                    color = Theme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = items.isEmpty(),
            errorMessage = errorMessage,
            onRetry = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isSelected = item.id in selectedIds
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleItem(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleItem(item) }
                            )
                            Text(
                                text = item.name,
                                style = Theme.typography.bodyLarge,
                                color = Theme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
                if (isPagingLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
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
            PaginationTrigger(
                list = items,
                listState = listState,
                remainingItemsToLoadNextPage = 3,
                loadNextItems = onLoadNext
            )
        }
    }
}

@Preview
@Composable
private fun ServicePickerSheetContentPreview() = Theme {
    Preview {
        ServicePickerSheetContent(
            services = listOf(
                ChurchService(
                    id = 1L,
                    name = "Primary Meeting",
                    createdAt = LocalDateTime(2026, 1, 1, 10, 0),
                    isResponsible = true,
                    educationalStages = emptyList(),
                    responsibleServants = emptyList(),
                    repeatedEvent = null
                )
            ),
            selectedServiceId = 1L,
            isLoading = false,
            isPagingLoading = false,
            isError = false,
            onSelectService = {},
            onLoadNext = {},
            onRetry = {}
        )
    }
}

@Preview
@Composable
private fun EventsPickerSheetContentPreview() = Theme {
    Preview {
        EventsPickerSheetContent(
            query = "",
            services = emptyList(),
            filterService = null,
            filterFromDate = null,
            filterToDate = null,
            events = listOf(
                ServiceEventSearchItem(
                    id = 10L,
                    serviceId = 1L,
                    serviceName = "Primary Meeting",
                    name = "Friday Lesson",
                    eventDate = LocalDate(2026, 5, 1),
                    startTime = LocalTime(16, 0),
                    endTime = LocalTime(18, 0),
                    attendeeCount = 42L
                )
            ),
            selectedEvents = emptyList(),
            isLoading = false,
            isPagingLoading = false,
            isError = false,
            onQueryChanged = {},
            onSelectFilterService = {},
            onOpenDatePicker = {},
            onClearFilterDates = {},
            onToggleEvent = {},
            onLoadNext = {},
            onRetry = {},
            onDone = {}
        )
    }
}

@Preview
@Composable
private fun MultiSelectLookupSheetContentPreview() = Theme {
    Preview {
        MultiSelectLookupSheetContent(
            title = stringResource(Res.string.attendance_export_select_stages),
            items = listOf(
                LookupResponse(id = 1L, name = "Primary", subItems = emptyList()),
                LookupResponse(id = 2L, name = "Preparatory", subItems = emptyList())
            ),
            selectedItems = listOf(LookupResponse(id = 1L, name = "Primary", subItems = emptyList())),
            isLoading = false,
            isPagingLoading = false,
            isError = false,
            errorMessage = stringResource(Res.string.failed_to_load_stages),
            onToggleItem = {},
            onLoadNext = {},
            onRetry = {},
            onDone = {}
        )
    }
}
