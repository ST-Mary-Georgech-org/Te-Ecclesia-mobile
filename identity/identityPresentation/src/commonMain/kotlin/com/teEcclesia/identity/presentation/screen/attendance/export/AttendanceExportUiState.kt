package com.teEcclesia.identity.presentation.screen.attendance.export

import com.teEcclesia.identity.domain.model.attendance.AttendanceExportAudience
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportScope
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.attendance_export_audience_all
import teecclesia.designsystem.generated.resources.attendance_export_audience_attendees_only
import teecclesia.designsystem.generated.resources.attendance_export_scope_full_service
import teecclesia.designsystem.generated.resources.attendance_export_scope_selected_events
import teecclesia.designsystem.generated.resources.role_khadem
import teecclesia.designsystem.generated.resources.role_makhdoom

data class AttendanceExportUiState(
    val preselectedServiceId: Long? = null,
    val preselectedServiceName: String? = null,
    val scope: AttendanceExportScope = AttendanceExportScope.FULL_SERVICE,
    val selectedService: ChurchService? = null,
    val fromDate: LocalDate? = null,
    val toDate: LocalDate? = null,
    val activeDatePickerTarget: ExportDatePickerTarget? = null,
    val selectedEvents: List<ServiceEventSearchItem> = emptyList(),
    val audience: AttendanceExportAudience = AttendanceExportAudience.ALL_MATCHING_USERS,
    val selectedRoles: List<UserRole> = emptyList(),
    val selectedStages: List<LookupResponse> = emptyList(),
    val selectedYears: List<LookupResponse> = emptyList(),
    val isServiceSheetOpen: Boolean = false,
    val services: List<ChurchService> = emptyList(),
    val isServicesLoading: Boolean = false,
    val isServicesPagingLoading: Boolean = false,
    val isServicesLoadFailed: Boolean = false,
    val isServicesLastPage: Boolean = false,
    val isEventsSheetOpen: Boolean = false,
    val eventSearchQuery: String = "",
    val eventFilterService: ChurchService? = null,
    val eventFilterFromDate: LocalDate? = null,
    val eventFilterToDate: LocalDate? = null,
    val searchedEvents: List<ServiceEventSearchItem> = emptyList(),
    val isEventsLoading: Boolean = false,
    val isEventsPagingLoading: Boolean = false,
    val isEventsLoadFailed: Boolean = false,
    val isEventsLastPage: Boolean = false,
    val isStagesSheetOpen: Boolean = false,
    val stages: List<LookupResponse> = emptyList(),
    val isStagesLoading: Boolean = false,
    val isStagesPagingLoading: Boolean = false,
    val isStagesLoadFailed: Boolean = false,
    val isStagesLastPage: Boolean = false,
    val isYearsSheetOpen: Boolean = false,
    val isExporting: Boolean = false,
    val isAdmin: Boolean = false
) {
    val effectiveServiceId: Long?
        get() = selectedService?.id ?: preselectedServiceId

    val effectiveServiceName: String?
        get() = selectedService?.name ?: preselectedServiceName

    val availableYears: List<LookupResponse>
        get() = selectedStages.flatMap { it.subItems }.distinctBy { it.id }

    val hasInvalidDateRange: Boolean
        get() = fromDate != null && toDate != null && toDate < fromDate

    val canExport: Boolean
        get() = !isExporting && !hasInvalidDateRange && when (scope) {
            AttendanceExportScope.FULL_SERVICE -> effectiveServiceId != null
            AttendanceExportScope.SELECTED_EVENTS -> selectedEvents.isNotEmpty()
        }
}

fun AttendanceExportScope.labelRes(): StringResource = when (this) {
    AttendanceExportScope.FULL_SERVICE -> Res.string.attendance_export_scope_full_service
    AttendanceExportScope.SELECTED_EVENTS -> Res.string.attendance_export_scope_selected_events
}

fun AttendanceExportAudience.labelRes(): StringResource = when (this) {
    AttendanceExportAudience.ALL_MATCHING_USERS -> Res.string.attendance_export_audience_all
    AttendanceExportAudience.ATTENDEES_ONLY -> Res.string.attendance_export_audience_attendees_only
}

fun UserRole.exportLabelRes(): StringResource = when (this) {
    UserRole.KHADEM -> Res.string.role_khadem
    else -> Res.string.role_makhdoom
}
