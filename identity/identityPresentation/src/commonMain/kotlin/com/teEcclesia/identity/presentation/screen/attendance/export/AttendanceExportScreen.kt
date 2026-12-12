package com.teEcclesia.identity.presentation.screen.attendance.export

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.Button
import com.teEcclesia.designsystem.components.button.TextButton
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.dialog.DatePicker
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.Preview
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportAudience
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportScope
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.identity.presentation.screen.attendance.export.components.EventsPickerSheet
import com.teEcclesia.identity.presentation.screen.attendance.export.components.MultiSelectLookupSheet
import com.teEcclesia.identity.presentation.screen.attendance.export.components.ServicePickerSheet
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.attendance_export_action
import teecclesia.designsystem.generated.resources.attendance_export_audience_label
import teecclesia.designsystem.generated.resources.attendance_export_clear
import teecclesia.designsystem.generated.resources.attendance_export_date_range_label
import teecclesia.designsystem.generated.resources.attendance_export_event_attendees_count
import teecclesia.designsystem.generated.resources.attendance_export_events_label
import teecclesia.designsystem.generated.resources.attendance_export_from_date
import teecclesia.designsystem.generated.resources.attendance_export_invalid_date_range
import teecclesia.designsystem.generated.resources.attendance_export_roles_label
import teecclesia.designsystem.generated.resources.attendance_export_scope_label
import teecclesia.designsystem.generated.resources.attendance_export_select_events
import teecclesia.designsystem.generated.resources.attendance_export_select_service
import teecclesia.designsystem.generated.resources.attendance_export_select_stages
import teecclesia.designsystem.generated.resources.attendance_export_select_years
import teecclesia.designsystem.generated.resources.attendance_export_selected_events_count
import teecclesia.designsystem.generated.resources.attendance_export_service_label
import teecclesia.designsystem.generated.resources.attendance_export_stages_label
import teecclesia.designsystem.generated.resources.attendance_export_title
import teecclesia.designsystem.generated.resources.attendance_export_to_date
import teecclesia.designsystem.generated.resources.attendance_export_years_label
import teecclesia.designsystem.generated.resources.failed_to_load_stages
import teecclesia.designsystem.generated.resources.ic_calendar
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_close

@Composable
fun AttendanceExportScreen(
    preselectedServiceId: Long?,
    preselectedServiceName: String?,
    viewModel: AttendanceExportViewModel = koinViewModel(
        parameters = { parametersOf(preselectedServiceId, preselectedServiceName) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AttendanceExportContent(
        state = state,
        listener = viewModel
    )

    val activeDateTarget = state.activeDatePickerTarget
    val initialPickerDate = when (activeDateTarget) {
        ExportDatePickerTarget.FROM_DATE -> state.fromDate
        ExportDatePickerTarget.TO_DATE -> state.toDate
        ExportDatePickerTarget.EVENT_FILTER_FROM -> state.eventFilterFromDate
        ExportDatePickerTarget.EVENT_FILTER_TO -> state.eventFilterToDate
        null -> null
    }
    DatePicker(
        showDialog = activeDateTarget != null,
        selectedDate = initialPickerDate,
        onDateSelected = viewModel::onDateSelected,
        onDismiss = viewModel::onDismissDatePicker
    )

    ServicePickerSheet(
        isVisible = state.isServiceSheetOpen,
        services = state.services,
        selectedServiceId = state.effectiveServiceId,
        isLoading = state.isServicesLoading,
        isPagingLoading = state.isServicesPagingLoading,
        isError = state.isServicesLoadFailed,
        onSelectService = viewModel::onSelectService,
        onLoadNext = viewModel::onLoadNextServices,
        onRetry = viewModel::onRetryServices,
        onDismiss = viewModel::onDismissServiceSheet
    )

    EventsPickerSheet(
        isVisible = state.isEventsSheetOpen,
        query = state.eventSearchQuery,
        services = state.services,
        filterService = state.eventFilterService,
        filterFromDate = state.eventFilterFromDate,
        filterToDate = state.eventFilterToDate,
        events = state.searchedEvents,
        selectedEvents = state.selectedEvents,
        isLoading = state.isEventsLoading,
        isPagingLoading = state.isEventsPagingLoading,
        isError = state.isEventsLoadFailed,
        onQueryChanged = viewModel::onEventSearchQueryChanged,
        onSelectFilterService = viewModel::onSelectEventFilterService,
        onOpenDatePicker = viewModel::onOpenDatePicker,
        onClearFilterDates = viewModel::onClearEventFilterDates,
        onToggleEvent = viewModel::onToggleEventSelection,
        onLoadNext = viewModel::onLoadNextEvents,
        onRetry = viewModel::onRetryEvents,
        onDismiss = viewModel::onDismissEventsSheet
    )

    MultiSelectLookupSheet(
        isVisible = state.isStagesSheetOpen,
        title = stringResource(Res.string.attendance_export_select_stages),
        items = state.stages,
        selectedItems = state.selectedStages,
        isLoading = state.isStagesLoading,
        isPagingLoading = state.isStagesPagingLoading,
        isError = state.isStagesLoadFailed,
        errorMessage = stringResource(Res.string.failed_to_load_stages),
        onToggleItem = viewModel::onToggleStage,
        onLoadNext = viewModel::onLoadNextStages,
        onRetry = viewModel::onRetryStages,
        onDismiss = viewModel::onDismissStagesSheet
    )

    MultiSelectLookupSheet(
        isVisible = state.isYearsSheetOpen,
        title = stringResource(Res.string.attendance_export_select_years),
        items = state.availableYears,
        selectedItems = state.selectedYears,
        isLoading = false,
        isPagingLoading = false,
        isError = false,
        errorMessage = "",
        onToggleItem = viewModel::onToggleYear,
        onLoadNext = {},
        onRetry = {},
        onDismiss = viewModel::onDismissYearsSheet
    )
}

@Composable
private fun AttendanceExportContent(
    state: AttendanceExportUiState,
    listener: AttendanceExportInteractionListener,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.attendance_export_title),
            onClickBack = listener::onClickBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle(text = stringResource(Res.string.attendance_export_scope_label))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttendanceExportScope.entries.forEach { scope ->
                    FilterChip(
                        selected = state.scope == scope,
                        onClick = { listener.onSelectScope(scope) },
                        label = {
                            Text(
                                text = stringResource(scope.labelRes()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }

            if (state.scope == AttendanceExportScope.FULL_SERVICE) {
                FullServiceSection(state = state, listener = listener)
            } else {
                SelectedEventsSection(state = state, listener = listener)
            }

            SectionTitle(text = stringResource(Res.string.attendance_export_audience_label))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttendanceExportAudience.entries.forEach { audience ->
                    FilterChip(
                        selected = state.audience == audience,
                        onClick = { listener.onSelectAudience(audience) },
                        label = {
                            Text(
                                text = stringResource(audience.labelRes()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }

            SectionTitle(text = stringResource(Res.string.attendance_export_roles_label))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(UserRole.MAKHDOOM, UserRole.KHADEM).forEach { role ->
                    FilterChip(
                        selected = role in state.selectedRoles,
                        onClick = { listener.onToggleRole(role) },
                        label = {
                            Text(
                                text = stringResource(role.exportLabelRes()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }

            SectionTitle(text = stringResource(Res.string.attendance_export_stages_label))
            SelectorCard(
                text = if (state.selectedStages.isEmpty()) {
                    stringResource(Res.string.attendance_export_select_stages)
                } else {
                    state.selectedStages.joinToString(", ") { it.name }
                },
                onClick = listener::onOpenStagesSheet,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (state.availableYears.isNotEmpty()) {
                SectionTitle(text = stringResource(Res.string.attendance_export_years_label))
                SelectorCard(
                    text = if (state.selectedYears.isEmpty()) {
                        stringResource(Res.string.attendance_export_select_years)
                    } else {
                        state.selectedYears.joinToString(", ") { it.name }
                    },
                    onClick = listener::onOpenYearsSheet,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        Button(
            onClick = listener::onClickExport,
            enabled = state.canExport,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (state.isExporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Theme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = stringResource(Res.string.attendance_export_action),
                    style = Theme.typography.labelLarge,
                    color = Theme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun FullServiceSection(
    state: AttendanceExportUiState,
    listener: AttendanceExportInteractionListener
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(text = stringResource(Res.string.attendance_export_service_label))
        SelectorCard(
            text = state.effectiveServiceName ?: stringResource(Res.string.attendance_export_select_service),
            onClick = listener::onOpenServiceSheet,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        SectionTitle(text = stringResource(Res.string.attendance_export_date_range_label))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DateSelectorCard(
                label = stringResource(Res.string.attendance_export_from_date),
                dateText = state.fromDate?.format(),
                onClick = { listener.onOpenDatePicker(ExportDatePickerTarget.FROM_DATE) },
                onClear = if (state.fromDate != null) listener::onClearFromDate else null,
                modifier = Modifier.weight(1f)
            )
            DateSelectorCard(
                label = stringResource(Res.string.attendance_export_to_date),
                dateText = state.toDate?.format(),
                onClick = { listener.onOpenDatePicker(ExportDatePickerTarget.TO_DATE) },
                onClear = if (state.toDate != null) listener::onClearToDate else null,
                modifier = Modifier.weight(1f)
            )
        }
        if (state.hasInvalidDateRange) {
            Text(
                text = stringResource(Res.string.attendance_export_invalid_date_range),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun SelectedEventsSection(
    state: AttendanceExportUiState,
    listener: AttendanceExportInteractionListener
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(text = stringResource(Res.string.attendance_export_events_label))
        SelectorCard(
            text = if (state.selectedEvents.isEmpty()) {
                stringResource(Res.string.attendance_export_select_events)
            } else {
                stringResource(
                    Res.string.attendance_export_selected_events_count,
                    state.selectedEvents.size
                )
            },
            onClick = listener::onOpenEventsSheet,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        state.selectedEvents.forEach { event ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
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
                    IconButton(onClick = { listener.onRemoveSelectedEvent(event) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_close),
                            contentDescription = null,
                            tint = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = Theme.typography.titleSmall,
        color = Theme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SelectorCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_down),
                contentDescription = null,
                tint = Theme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DateSelectorCard(
    label: String,
    dateText: String?,
    onClick: () -> Unit,
    onClear: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
                if (onClear != null) {
                    TextButton(onClick = onClear) {
                        Text(
                            text = stringResource(Res.string.attendance_export_clear),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.primary
                        )
                    }
                } else {
                    Icon(
                        painter = painterResource(Res.drawable.ic_calendar),
                        contentDescription = null,
                        tint = Theme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateText ?: "-",
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurface
            )
        }
    }
}

@Preview
@Composable
private fun AttendanceExportContentPreview() = Theme {
    Preview {
        AttendanceExportContent(
            state = AttendanceExportUiState(
                preselectedServiceId = 1L,
                preselectedServiceName = "Primary Meeting"
            ),
            listener = object : AttendanceExportInteractionListener {
                override fun onClickBack() {}
                override fun onSelectScope(scope: AttendanceExportScope) {}
                override fun onOpenServiceSheet() {}
                override fun onDismissServiceSheet() {}
                override fun onSelectService(service: ChurchService) {}
                override fun onLoadNextServices() {}
                override fun onRetryServices() {}
                override fun onOpenDatePicker(target: ExportDatePickerTarget) {}
                override fun onDismissDatePicker() {}
                override fun onDateSelected(date: LocalDate) {}
                override fun onClearFromDate() {}
                override fun onClearToDate() {}
                override fun onOpenEventsSheet() {}
                override fun onDismissEventsSheet() {}
                override fun onEventSearchQueryChanged(query: String) {}
                override fun onSelectEventFilterService(service: ChurchService?) {}
                override fun onClearEventFilterDates() {}
                override fun onToggleEventSelection(event: ServiceEventSearchItem) {}
                override fun onRemoveSelectedEvent(event: ServiceEventSearchItem) {}
                override fun onLoadNextEvents() {}
                override fun onRetryEvents() {}
                override fun onSelectAudience(audience: AttendanceExportAudience) {}
                override fun onToggleRole(role: UserRole) {}
                override fun onOpenStagesSheet() {}
                override fun onDismissStagesSheet() {}
                override fun onToggleStage(stage: LookupResponse) {}
                override fun onLoadNextStages() {}
                override fun onRetryStages() {}
                override fun onOpenYearsSheet() {}
                override fun onDismissYearsSheet() {}
                override fun onToggleYear(year: LookupResponse) {}
                override fun onClickExport() {}
            }
        )
    }
}
