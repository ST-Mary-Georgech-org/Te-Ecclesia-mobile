package com.teEcclesia.identity.presentation.screen.attendance.export

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.ExcelFileSaver
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportAudience
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportParam
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportScope
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.identity.domain.repository.AttendanceRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.identity.presentation.util.toPagedData
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.attendance_export_cancelled
import teecclesia.designsystem.generated.resources.attendance_export_success
import teecclesia.designsystem.generated.resources.failed_to_export_attendance
import kotlin.time.Duration.Companion.milliseconds

class AttendanceExportViewModel(
    preselectedServiceId: Long?,
    preselectedServiceName: String?,
    private val attendanceRepository: AttendanceRepository,
    private val lookupRepository: LookupRepository,
    private val authorizationService: AuthorizationService,
    private val saveExcel: suspend (String, ByteArray) -> Boolean = ExcelFileSaver::saveExcelFile
) : BaseViewModel<AttendanceExportUiState>(
    AttendanceExportUiState(
        preselectedServiceId = preselectedServiceId,
        preselectedServiceName = preselectedServiceName
    )
), AttendanceExportInteractionListener {

    private var eventSearchJob: Job? = null

    private val servicesPaginator = createPaginator(
        loadPage = { page ->
            attendanceRepository.getServices(page = page, size = PAGE_SIZE).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                val filtered = if (current.isAdmin) {
                    items.data
                } else {
                    items.data.filter { it.isResponsible }
                }
                val preselectedMatch = current.preselectedServiceId?.let { id ->
                    filtered.firstOrNull { it.id == id }
                }
                current.copy(
                    services = (current.services + filtered).distinctBy { it.id },
                    selectedService = current.selectedService ?: preselectedMatch,
                    isServicesLoading = false,
                    isServicesPagingLoading = false,
                    isServicesLoadFailed = false,
                    isServicesLastPage = items.isLastPage
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.services.isEmpty()) {
                    current.copy(isServicesLoading = loading)
                } else {
                    current.copy(isServicesPagingLoading = loading)
                }
            }
        },
        onReset = {
            updateState {
                it.copy(
                    services = emptyList(),
                    isServicesLoadFailed = false,
                    isServicesLastPage = false
                )
            }
        },
        onError = {
            updateState {
                it.copy(
                    isServicesLoading = false,
                    isServicesPagingLoading = false,
                    isServicesLoadFailed = true
                )
            }
        }
    )

    private val eventsPaginator = createPaginator(
        loadPage = { page ->
            val current = state.value
            attendanceRepository.searchEvents(
                query = current.eventSearchQuery.trim().ifEmpty { null },
                serviceId = current.eventFilterService?.id,
                fromDate = current.eventFilterFromDate,
                toDate = current.eventFilterToDate,
                managedOnly = !current.isAdmin,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    searchedEvents = (current.searchedEvents + items.data).distinctBy { it.id },
                    isEventsLoading = false,
                    isEventsPagingLoading = false,
                    isEventsLoadFailed = false,
                    isEventsLastPage = items.isLastPage
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.searchedEvents.isEmpty()) {
                    current.copy(isEventsLoading = loading)
                } else {
                    current.copy(isEventsPagingLoading = loading)
                }
            }
        },
        onReset = {
            updateState {
                it.copy(
                    searchedEvents = emptyList(),
                    isEventsLoadFailed = false,
                    isEventsLastPage = false
                )
            }
        },
        onError = {
            updateState {
                it.copy(
                    isEventsLoading = false,
                    isEventsPagingLoading = false,
                    isEventsLoadFailed = true
                )
            }
        }
    )

    private val stagesPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getEducationalStages(PageQuery(page = page, size = PAGE_SIZE)).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    stages = (current.stages + items.data).distinctBy { it.id },
                    isStagesLoading = false,
                    isStagesPagingLoading = false,
                    isStagesLoadFailed = false,
                    isStagesLastPage = items.isLastPage
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.stages.isEmpty()) {
                    current.copy(isStagesLoading = loading)
                } else {
                    current.copy(isStagesPagingLoading = loading)
                }
            }
        },
        onReset = {
            updateState {
                it.copy(
                    stages = emptyList(),
                    isStagesLoadFailed = false,
                    isStagesLastPage = false
                )
            }
        },
        onError = {
            updateState {
                it.copy(
                    isStagesLoading = false,
                    isStagesPagingLoading = false,
                    isStagesLoadFailed = true
                )
            }
        }
    )

    init {
        val isAdmin = authorizationService.getUserRole() == UserRole.ADMIN
        updateState { it.copy(isAdmin = isAdmin) }
        servicesPaginator.reset()
        stagesPaginator.reset()
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onSelectScope(scope: AttendanceExportScope) {
        updateState { it.copy(scope = scope) }
    }

    override fun onOpenServiceSheet() {
        updateState { it.copy(isServiceSheetOpen = true) }
    }

    override fun onDismissServiceSheet() {
        updateState { it.copy(isServiceSheetOpen = false) }
    }

    override fun onSelectService(service: ChurchService) {
        updateState {
            it.copy(
                selectedService = service,
                preselectedServiceId = service.id,
                preselectedServiceName = service.name,
                isServiceSheetOpen = false
            )
        }
    }

    override fun onLoadNextServices() {
        val current = state.value
        if (!current.isServicesLastPage && !current.isServicesPagingLoading && !current.isServicesLoading) {
            servicesPaginator.loadNextItems()
        }
    }

    override fun onRetryServices() {
        servicesPaginator.reset()
    }

    override fun onOpenDatePicker(target: ExportDatePickerTarget) {
        updateState { it.copy(activeDatePickerTarget = target) }
    }

    override fun onDismissDatePicker() {
        updateState { it.copy(activeDatePickerTarget = null) }
    }

    override fun onDateSelected(date: LocalDate) {
        val target = state.value.activeDatePickerTarget ?: return
        when (target) {
            ExportDatePickerTarget.FROM_DATE -> {
                updateState { it.copy(fromDate = date, activeDatePickerTarget = null) }
            }
            ExportDatePickerTarget.TO_DATE -> {
                updateState { it.copy(toDate = date, activeDatePickerTarget = null) }
            }
            ExportDatePickerTarget.EVENT_FILTER_FROM -> {
                updateState { it.copy(eventFilterFromDate = date, activeDatePickerTarget = null) }
                eventsPaginator.reset()
            }
            ExportDatePickerTarget.EVENT_FILTER_TO -> {
                updateState { it.copy(eventFilterToDate = date, activeDatePickerTarget = null) }
                eventsPaginator.reset()
            }
        }
    }

    override fun onClearFromDate() {
        updateState { it.copy(fromDate = null) }
    }

    override fun onClearToDate() {
        updateState { it.copy(toDate = null) }
    }

    override fun onOpenEventsSheet() {
        updateState { it.copy(isEventsSheetOpen = true) }
        if (state.value.searchedEvents.isEmpty() && !state.value.isEventsLoading) {
            eventsPaginator.reset()
        }
    }

    override fun onDismissEventsSheet() {
        updateState { it.copy(isEventsSheetOpen = false) }
    }

    override fun onEventSearchQueryChanged(query: String) {
        updateState { it.copy(eventSearchQuery = query) }
        eventSearchJob?.cancel()
        eventSearchJob = launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            eventsPaginator.reset()
        }
    }

    override fun onSelectEventFilterService(service: ChurchService?) {
        updateState { it.copy(eventFilterService = service) }
        eventsPaginator.reset()
    }

    override fun onClearEventFilterDates() {
        updateState { it.copy(eventFilterFromDate = null, eventFilterToDate = null) }
        eventsPaginator.reset()
    }

    override fun onToggleEventSelection(event: ServiceEventSearchItem) {
        updateState { current ->
            val exists = current.selectedEvents.any { it.id == event.id }
            val updated = if (exists) {
                current.selectedEvents.filterNot { it.id == event.id }
            } else {
                current.selectedEvents + event
            }
            current.copy(selectedEvents = updated)
        }
    }

    override fun onRemoveSelectedEvent(event: ServiceEventSearchItem) {
        updateState { current ->
            current.copy(selectedEvents = current.selectedEvents.filterNot { it.id == event.id })
        }
    }

    override fun onLoadNextEvents() {
        val current = state.value
        if (!current.isEventsLastPage && !current.isEventsPagingLoading && !current.isEventsLoading) {
            eventsPaginator.loadNextItems()
        }
    }

    override fun onRetryEvents() {
        eventsPaginator.reset()
    }

    override fun onSelectAudience(audience: AttendanceExportAudience) {
        updateState { it.copy(audience = audience) }
    }

    override fun onToggleRole(role: UserRole) {
        updateState { current ->
            val updated = if (current.selectedRoles.contains(role)) {
                current.selectedRoles - role
            } else {
                current.selectedRoles + role
            }
            current.copy(selectedRoles = updated)
        }
    }

    override fun onOpenStagesSheet() {
        updateState { it.copy(isStagesSheetOpen = true) }
    }

    override fun onDismissStagesSheet() {
        updateState { it.copy(isStagesSheetOpen = false) }
    }

    override fun onToggleStage(stage: LookupResponse) {
        updateState { current ->
            val exists = current.selectedStages.any { it.id == stage.id }
            val updatedStages = if (exists) {
                current.selectedStages.filterNot { it.id == stage.id }
            } else {
                current.selectedStages + stage
            }
            val validYearIds = updatedStages.flatMap { it.subItems }.map { it.id }.toSet()
            val updatedYears = current.selectedYears.filter { it.id in validYearIds }
            current.copy(
                selectedStages = updatedStages,
                selectedYears = updatedYears
            )
        }
    }

    override fun onLoadNextStages() {
        val current = state.value
        if (!current.isStagesLastPage && !current.isStagesPagingLoading && !current.isStagesLoading) {
            stagesPaginator.loadNextItems()
        }
    }

    override fun onRetryStages() {
        stagesPaginator.reset()
    }

    override fun onOpenYearsSheet() {
        updateState { it.copy(isYearsSheetOpen = true) }
    }

    override fun onDismissYearsSheet() {
        updateState { it.copy(isYearsSheetOpen = false) }
    }

    override fun onToggleYear(year: LookupResponse) {
        updateState { current ->
            val exists = current.selectedYears.any { it.id == year.id }
            val updatedYears = if (exists) {
                current.selectedYears.filterNot { it.id == year.id }
            } else {
                current.selectedYears + year
            }
            current.copy(selectedYears = updatedYears)
        }
    }

    override fun onClickExport() {
        val current = state.value
        if (!current.canExport) return
        val param = AttendanceExportParam(
            scope = current.scope,
            serviceId = if (current.scope == AttendanceExportScope.FULL_SERVICE) current.effectiveServiceId else null,
            eventIds = if (current.scope == AttendanceExportScope.SELECTED_EVENTS) {
                current.selectedEvents.map { it.id }
            } else {
                null
            },
            fromDate = if (current.scope == AttendanceExportScope.FULL_SERVICE) current.fromDate else null,
            toDate = if (current.scope == AttendanceExportScope.FULL_SERVICE) current.toDate else null,
            audience = current.audience,
            roles = current.selectedRoles.takeIf { it.isNotEmpty() },
            educationalStageIds = current.selectedStages.map { it.id }.takeIf { it.isNotEmpty() },
            educationalYearIds = current.selectedYears.map { it.id }.takeIf { it.isNotEmpty() }
        )
        val suggestedName = buildSuggestedFileName(current)
        tryToCall(
            onStart = { updateState { it.copy(isExporting = true) } },
            block = {
                val bytes = attendanceRepository.exportAttendanceExcel(param)
                saveExcel(suggestedName, bytes)
            },
            onSuccess = { saved ->
                updateState { it.copy(isExporting = false) }
                if (saved) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.attendance_export_success),
                        isSuccess = true
                    )
                } else {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.attendance_export_cancelled),
                        isSuccess = false
                    )
                }
            },
            onError = { throwable ->
                updateState { it.copy(isExporting = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_export_attendance),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun buildSuggestedFileName(current: AttendanceExportUiState): String {
        val raw = when (current.scope) {
            AttendanceExportScope.FULL_SERVICE -> current.effectiveServiceName ?: "attendance_service"
            AttendanceExportScope.SELECTED_EVENTS -> "attendance_events"
        }
        val safe = raw.map { ch ->
            if (ch.isLetterOrDigit() || ch == '-' || ch == '_') ch else '_'
        }.joinToString("").trim('_').ifEmpty { "attendance_export" }
        return "${safe}_attendance"
    }

    private companion object {
        const val PAGE_SIZE = 20
        const val SEARCH_DEBOUNCE_MS = 300
    }
}
