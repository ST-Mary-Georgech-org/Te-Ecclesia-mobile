package com.teEcclesia.notifications.presentation.screen.adminSend

import com.teEcclesia.identity.domain.model.attendance.AttendeeUserPreview
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

interface AdminSendNotificationInteractionListener {
    fun onClickBack()
    fun onClickManageScheduled()
    fun onSendModeSelected(mode: NotificationSendMode)
    fun onScheduleNameChanged(name: String)
    fun onRecurrenceTypeSelected(type: NotificationRecurrenceType)
    fun onIntervalChanged(text: String)
    fun onClickSendTime()
    fun onSendTimeSelected(time: LocalTime)
    fun onDismissSendTimePicker()
    fun onToggleDayOfWeek(day: DayOfWeek)
    fun onClickSelectDaysOfMonth()
    fun onToggleDayOfMonth(day: Int)
    fun onDismissDaysOfMonthSheet()
    fun onClickStartDate()
    fun onStartDateSelected(date: LocalDate)
    fun onClearStartDate()
    fun onDismissStartDatePicker()
    fun onClickEndDate()
    fun onEndDateSelected(date: LocalDate)
    fun onClearEndDate()
    fun onDismissEndDatePicker()
    fun onToggleScheduleActive(active: Boolean)
    fun onTargetModeSelected(mode: RecipientTargetMode)
    fun onTitleChanged(title: String)
    fun onBodyChanged(body: String)

    fun onUserSearchQueryChanged(query: String)
    fun onSelectSuggestedUser(user: AttendeeUserPreview)
    fun onRemoveSelectedUser(user: AttendeeUserPreview)
    fun onDismissSuggestionsDropdown()

    fun onToggleRoleDropdown()
    fun onSelectRole(role: UserRole?)
    fun onDismissRoleDropdown()

    fun onToggleStageSheet(isVisible: Boolean)
    fun onSelectStage(stage: LookupResponse?)
    fun onLoadNextStages()
    fun onRetryLoadStages()

    fun onTogglePayloadExpanded()
    fun onAddPayloadItem()
    fun onPayloadKeyChanged(id: String, key: String)
    fun onPayloadValueChanged(id: String, value: String)
    fun onRemovePayloadItem(id: String)

    fun onClickSend()
    fun onDismissSuccessBanner()
}
