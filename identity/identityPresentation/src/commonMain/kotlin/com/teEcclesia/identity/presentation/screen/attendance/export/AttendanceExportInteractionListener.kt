package com.teEcclesia.identity.presentation.screen.attendance.export

import com.teEcclesia.identity.domain.model.attendance.AttendanceExportAudience
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportScope
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.LocalDate

interface AttendanceExportInteractionListener {
    fun onClickBack()
    fun onSelectScope(scope: AttendanceExportScope)
    fun onOpenServiceSheet()
    fun onDismissServiceSheet()
    fun onSelectService(service: ChurchService)
    fun onLoadNextServices()
    fun onRetryServices()
    fun onOpenDatePicker(target: ExportDatePickerTarget)
    fun onDismissDatePicker()
    fun onDateSelected(date: LocalDate)
    fun onClearFromDate()
    fun onClearToDate()
    fun onOpenEventsSheet()
    fun onDismissEventsSheet()
    fun onEventSearchQueryChanged(query: String)
    fun onSelectEventFilterService(service: ChurchService?)
    fun onClearEventFilterDates()
    fun onToggleEventSelection(event: ServiceEventSearchItem)
    fun onRemoveSelectedEvent(event: ServiceEventSearchItem)
    fun onLoadNextEvents()
    fun onRetryEvents()
    fun onSelectAudience(audience: AttendanceExportAudience)
    fun onToggleRole(role: UserRole)
    fun onOpenStagesSheet()
    fun onDismissStagesSheet()
    fun onToggleStage(stage: LookupResponse)
    fun onLoadNextStages()
    fun onRetryStages()
    fun onOpenYearsSheet()
    fun onDismissYearsSheet()
    fun onToggleYear(year: LookupResponse)
    fun onClickExport()
}
