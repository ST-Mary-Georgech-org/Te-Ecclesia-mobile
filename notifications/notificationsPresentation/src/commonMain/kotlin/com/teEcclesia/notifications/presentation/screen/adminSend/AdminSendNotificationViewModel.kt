package com.teEcclesia.notifications.presentation.screen.adminSend

import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.domain.model.attendance.AttendeeUserPreview
import com.teEcclesia.identity.domain.repository.AttendanceRepository
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.notifications.api.ScheduledNotificationsRoute
import com.teEcclesia.notifications.domain.model.AdminSendNotificationParam
import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.notifications.domain.model.ScheduledNotificationParam
import com.teEcclesia.notifications.domain.repository.NotificationRepository
import com.teEcclesia.notifications.presentation.util.toPagedData
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_days_of_month_required
import teecclesia.designsystem.generated.resources.error_days_of_week_required
import teecclesia.designsystem.generated.resources.error_end_date_before_start
import teecclesia.designsystem.generated.resources.error_invalid_interval
import teecclesia.designsystem.generated.resources.failed_to_load_scheduled_notifications
import teecclesia.designsystem.generated.resources.failed_to_save_scheduled_notification
import teecclesia.designsystem.generated.resources.failed_to_send_notification
import teecclesia.designsystem.generated.resources.please_enter_notification_body
import teecclesia.designsystem.generated.resources.please_enter_notification_title
import teecclesia.designsystem.generated.resources.please_select_recipients
import teecclesia.designsystem.generated.resources.scheduled_notification_name_required
import teecclesia.designsystem.generated.resources.scheduled_notification_saved_successfully
import kotlin.time.Duration.Companion.milliseconds

class AdminSendNotificationViewModel(
    private val scheduledNotificationId: Long?,
    private val notificationRepository: NotificationRepository,
    private val attendanceRepository: AttendanceRepository,
    private val lookupRepository: LookupRepository
) : BaseViewModel<AdminSendNotificationUiState>(
    AdminSendNotificationUiState(
        editingScheduledId = scheduledNotificationId,
        isLoadingSchedule = scheduledNotificationId != null,
        sendMode = if (scheduledNotificationId != null) {
            NotificationSendMode.SCHEDULED
        } else {
            NotificationSendMode.IMMEDIATE
        }
    )
),
    AdminSendNotificationInteractionListener {

    private val pageSize = 20
    private var searchJob: Job? = null
    private var payloadCounter: Int = 0

    private val stagesPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            lookupRepository.getEducationalStages(
                pageQuery = PageQuery(page = page, size = pageSize),
                forRole = state.value.selectedRole
            ).toPagedData()
        },
        onSuccess = { items ->
            updateState {
                copy(
                    educationalStages = educationalStages + items.data,
                    isLoadingStages = false,
                    isStageLoadFailed = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { copy(isLoadingStages = loading) }
        },
        onReset = {
            updateState { copy(educationalStages = emptyList(), isLoadingStages = false, isStageLoadFailed = false) }
        },
        onError = {
            updateState { copy(isLoadingStages = false, isStageLoadFailed = true) }
        }
    )

    init {
        loadEducationalStages()
        if (scheduledNotificationId != null) {
            loadScheduledNotificationForEdit(scheduledNotificationId)
        }
    }

    private fun loadScheduledNotificationForEdit(id: Long) {
        tryToCall(
            onStart = { updateState { copy(isLoadingSchedule = true) } },
            block = { notificationRepository.getScheduledNotificationById(id) },
            onSuccess = { detail ->
                val targetMode = if (detail.targetUsers.isNotEmpty()) {
                    RecipientTargetMode.SPECIFIC_USERS
                } else {
                    RecipientTargetMode.TARGET_GROUP
                }
                val selectedUsers = detail.targetUsers.map { user ->
                    AttendeeUserPreview(
                        id = user.id,
                        name = user.name,
                        role = user.role,
                        stageName = user.stageName,
                        yearName = user.yearName,
                        code = user.code,
                        imageUrl = user.imageUrl
                    )
                }
                val stageId = detail.educationalStageId
                val stageName = detail.educationalStageName
                val selectedStage = if (stageId != null && stageName != null) {
                    LookupResponse(
                        id = stageId,
                        name = stageName,
                        subItems = emptyList()
                    )
                } else {
                    null
                }
                val payloadItems = detail.dataPayload.entries.map { (k, v) ->
                    PayloadItemUiState(id = (++payloadCounter).toString(), key = k, value = v)
                }
                updateState {
                    copy(
                        sendMode = NotificationSendMode.SCHEDULED,
                        scheduleName = detail.name,
                        title = detail.title,
                        body = detail.body,
                        targetMode = targetMode,
                        selectedUsers = selectedUsers,
                        selectedRole = detail.targetRole,
                        selectedEducationalStage = selectedStage,
                        payloadItems = payloadItems,
                        isPayloadExpanded = payloadItems.isNotEmpty(),
                        recurrenceType = detail.recurrenceType,
                        intervalText = detail.intervalValue.toString(),
                        sendTime = detail.sendTime,
                        selectedDaysOfWeek = detail.daysOfWeek.toSet().ifEmpty { setOf(DayOfWeek.SUNDAY) },
                        selectedDaysOfMonth = detail.daysOfMonth.toSet().ifEmpty { setOf(1) },
                        startDate = detail.startDate,
                        endDate = detail.endDate,
                        isScheduleActive = detail.active
                    )
                }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_scheduled_notifications),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(isLoadingSchedule = false) } }
        )
    }

    private fun loadEducationalStages() {
        stagesPaginator.reset()
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onClickManageScheduled() {
        navigate(ScheduledNotificationsRoute)
    }

    override fun onSendModeSelected(mode: NotificationSendMode) {
        if (scheduledNotificationId != null) return
        updateState { copy(sendMode = mode, isSuccessBannerVisible = false, scheduleError = null) }
    }

    override fun onScheduleNameChanged(name: String) {
        updateState { copy(scheduleName = name, scheduleNameError = null) }
    }

    override fun onRecurrenceTypeSelected(type: NotificationRecurrenceType) {
        updateState { copy(recurrenceType = type, scheduleError = null, intervalError = null) }
    }

    override fun onIntervalChanged(text: String) {
        val digits = text.filter { it.isDigit() }.take(4)
        updateState { copy(intervalText = digits, intervalError = null) }
    }

    override fun onClickSendTime() {
        updateState { copy(isSendTimePickerVisible = true) }
    }

    override fun onSendTimeSelected(time: LocalTime) {
        updateState { copy(sendTime = time, isSendTimePickerVisible = false) }
    }

    override fun onDismissSendTimePicker() {
        updateState { copy(isSendTimePickerVisible = false) }
    }

    override fun onToggleDayOfWeek(day: DayOfWeek) {
        updateState { current ->
            val updated = if (day in current.selectedDaysOfWeek) {
                current.selectedDaysOfWeek - day
            } else {
                current.selectedDaysOfWeek + day
            }
            current.copy(selectedDaysOfWeek = updated, scheduleError = null)
        }
    }

    override fun onClickSelectDaysOfMonth() {
        updateState { copy(isDaysOfMonthSheetVisible = true) }
    }

    override fun onToggleDayOfMonth(day: Int) {
        updateState { current ->
            val updated = if (day in current.selectedDaysOfMonth) {
                current.selectedDaysOfMonth - day
            } else {
                current.selectedDaysOfMonth + day
            }
            current.copy(selectedDaysOfMonth = updated, scheduleError = null)
        }
    }

    override fun onDismissDaysOfMonthSheet() {
        updateState { copy(isDaysOfMonthSheetVisible = false) }
    }

    override fun onClickStartDate() {
        updateState { copy(isStartDatePickerVisible = true) }
    }

    override fun onStartDateSelected(date: LocalDate) {
        updateState { copy(startDate = date, isStartDatePickerVisible = false, scheduleError = null) }
    }

    override fun onClearStartDate() {
        updateState { copy(startDate = null, scheduleError = null) }
    }

    override fun onDismissStartDatePicker() {
        updateState { copy(isStartDatePickerVisible = false) }
    }

    override fun onClickEndDate() {
        updateState { copy(isEndDatePickerVisible = true) }
    }

    override fun onEndDateSelected(date: LocalDate) {
        updateState { copy(endDate = date, isEndDatePickerVisible = false, scheduleError = null) }
    }

    override fun onClearEndDate() {
        updateState { copy(endDate = null, scheduleError = null) }
    }

    override fun onDismissEndDatePicker() {
        updateState { copy(isEndDatePickerVisible = false) }
    }

    override fun onToggleScheduleActive(active: Boolean) {
        updateState { copy(isScheduleActive = active) }
    }

    override fun onTargetModeSelected(mode: RecipientTargetMode) {
        updateState { copy(targetMode = mode) }
    }

    override fun onTitleChanged(title: String) {
        updateState { copy(title = title, titleError = null) }
    }

    override fun onBodyChanged(body: String) {
        updateState { copy(body = body, bodyError = null) }
    }

    override fun onUserSearchQueryChanged(query: String) {
        updateState { copy(userSearchQuery = query) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            searchJob = launch {
                delay(300.milliseconds)
                searchCandidates(trimmed)
            }
        } else {
            updateState {
                copy(
                    suggestedUsers = emptyList(),
                    isSuggestionsDropdownVisible = false,
                    isSearchingSuggestions = false
                )
            }
        }
    }

    private fun searchCandidates(query: String) {
        tryToCall(
            onStart = { updateState { copy(isSearchingSuggestions = true) } },
            block = { attendanceRepository.searchUsers(query) },
            onSuccess = { users ->
                updateState {
                    copy(
                        suggestedUsers = users,
                        isSuggestionsDropdownVisible = users.isNotEmpty()
                    )
                }
            },
            onError = {
                updateState { copy(suggestedUsers = emptyList(), isSuggestionsDropdownVisible = false) }
            },
            onEnd = { updateState { copy(isSearchingSuggestions = false) } }
        )
    }

    override fun onSelectSuggestedUser(user: AttendeeUserPreview) {
        updateState {
            val current = selectedUsers
            val updated = if (current.none { it.id == user.id }) current + user else current
            copy(
                selectedUsers = updated,
                userSearchQuery = "",
                suggestedUsers = emptyList(),
                isSuggestionsDropdownVisible = false
            )
        }
    }

    override fun onRemoveSelectedUser(user: AttendeeUserPreview) {
        updateState {
            copy(selectedUsers = selectedUsers.filter { it.id != user.id })
        }
    }

    override fun onDismissSuggestionsDropdown() {
        updateState { copy(isSuggestionsDropdownVisible = false) }
    }

    override fun onToggleRoleDropdown() {
        updateState { copy(isRoleDropdownExpanded = !isRoleDropdownExpanded) }
    }

    override fun onSelectRole(role: UserRole?) {
        updateState {
            val stage = if (role == null || role == UserRole.KHADEM || role == UserRole.MAKHDOOM) {
                selectedEducationalStage
            } else {
                null
            }
            copy(
                selectedRole = role,
                selectedEducationalStage = stage,
                isRoleDropdownExpanded = false
            )
        }
        if (role == null || role == UserRole.KHADEM || role == UserRole.MAKHDOOM) {
            stagesPaginator.reset()
        }
    }

    override fun onDismissRoleDropdown() {
        updateState { copy(isRoleDropdownExpanded = false) }
    }

    override fun onToggleStageSheet(isVisible: Boolean) {
        updateState { copy(isStageSheetVisible = isVisible) }
    }

    override fun onSelectStage(stage: LookupResponse?) {
        updateState { copy(selectedEducationalStage = stage, isStageSheetVisible = false) }
    }

    override fun onLoadNextStages() {
        if (!state.value.isLoadingStages && !state.value.isStageLoadFailed) {
            stagesPaginator.loadNextItems()
        }
    }

    override fun onRetryLoadStages() {
        stagesPaginator.reset()
    }

    override fun onTogglePayloadExpanded() {
        updateState { copy(isPayloadExpanded = !isPayloadExpanded) }
    }

    override fun onAddPayloadItem() {
        val nextId = (++payloadCounter).toString()
        updateState {
            copy(
                payloadItems = payloadItems + PayloadItemUiState(id = nextId),
                isPayloadExpanded = true
            )
        }
    }

    override fun onPayloadKeyChanged(id: String, key: String) {
        updateState {
            copy(
                payloadItems = payloadItems.map {
                    if (it.id == id) it.copy(key = key) else it
                }
            )
        }
    }

    override fun onPayloadValueChanged(id: String, value: String) {
        updateState {
            copy(
                payloadItems = payloadItems.map {
                    if (it.id == id) it.copy(value = value) else it
                }
            )
        }
    }

    override fun onRemovePayloadItem(id: String) {
        updateState {
            copy(payloadItems = payloadItems.filter { it.id != id })
        }
    }

    override fun onClickSend() {
        val currentState = state.value
        var hasError = false

        if (currentState.title.trim().isBlank()) {
            updateState { copy(titleError = UiText.StringRes(Res.string.please_enter_notification_title)) }
            hasError = true
        }

        if (currentState.body.trim().isBlank()) {
            updateState { copy(bodyError = UiText.StringRes(Res.string.please_enter_notification_body)) }
            hasError = true
        }

        if (currentState.targetMode == RecipientTargetMode.SPECIFIC_USERS && currentState.selectedUsers.isEmpty()) {
            showSnackBar(
                title = UiText.StringRes(Res.string.please_select_recipients),
                isSuccess = false
            )
            hasError = true
        }

        if (hasError) return

        val userIds = if (currentState.targetMode == RecipientTargetMode.SPECIFIC_USERS) {
            currentState.selectedUsers.map { it.id }
        } else {
            null
        }

        val role = if (currentState.targetMode == RecipientTargetMode.TARGET_GROUP) {
            currentState.selectedRole
        } else {
            null
        }

        val educationalStageId = if (currentState.targetMode == RecipientTargetMode.TARGET_GROUP && currentState.isEducationalStageVisible) {
            currentState.selectedEducationalStage?.id
        } else {
            null
        }

        val payloadMap = currentState.payloadItems
            .filter { it.key.isNotBlank() }
            .associate { it.key.trim() to it.value.trim() }

        if (currentState.sendMode == NotificationSendMode.SCHEDULED) {
            submitScheduledNotification(
                currentState = currentState,
                userIds = userIds,
                role = role,
                educationalStageId = educationalStageId,
                payloadMap = payloadMap.ifEmpty { null }
            )
            return
        }

        val param = AdminSendNotificationParam(
            title = currentState.title.trim(),
            body = currentState.body.trim(),
            userIds = userIds,
            role = role,
            educationalStageId = educationalStageId,
            dataPayload = payloadMap.ifEmpty { null }
        )

        tryToCall(
            onStart = { updateState { copy(actionButtonState = AppButtonState.Loading, isSuccessBannerVisible = false) } },
            block = { notificationRepository.sendAdminNotification(param) },
            onSuccess = {
                updateState { copy(isSuccessBannerVisible = true) }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_send_notification),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(actionButtonState = AppButtonState.Enabled) } }
        )
    }

    private fun submitScheduledNotification(
        currentState: AdminSendNotificationUiState,
        userIds: List<String>?,
        role: UserRole?,
        educationalStageId: Long?,
        payloadMap: Map<String, String>?
    ) {
        var hasScheduleError = false
        if (currentState.scheduleName.trim().isBlank()) {
            updateState { copy(scheduleNameError = UiText.StringRes(Res.string.scheduled_notification_name_required)) }
            hasScheduleError = true
        }

        val intervalValue = when (currentState.recurrenceType) {
            NotificationRecurrenceType.HOURLY,
            NotificationRecurrenceType.DAILY -> {
                val parsed = currentState.intervalText.toIntOrNull()
                if (parsed == null || parsed < 1) {
                    updateState { copy(intervalError = UiText.StringRes(Res.string.error_invalid_interval)) }
                    hasScheduleError = true
                    1
                } else {
                    parsed
                }
            }
            NotificationRecurrenceType.WEEKLY,
            NotificationRecurrenceType.MONTHLY -> 1
        }

        if (currentState.recurrenceType == NotificationRecurrenceType.WEEKLY && currentState.selectedDaysOfWeek.isEmpty()) {
            updateState { copy(scheduleError = UiText.StringRes(Res.string.error_days_of_week_required)) }
            hasScheduleError = true
        }

        if (currentState.recurrenceType == NotificationRecurrenceType.MONTHLY && currentState.selectedDaysOfMonth.isEmpty()) {
            updateState { copy(scheduleError = UiText.StringRes(Res.string.error_days_of_month_required)) }
            hasScheduleError = true
        }

        if (currentState.startDate != null && currentState.endDate != null && currentState.endDate < currentState.startDate) {
            updateState { copy(scheduleError = UiText.StringRes(Res.string.error_end_date_before_start)) }
            hasScheduleError = true
        }

        if (hasScheduleError) return

        val param = ScheduledNotificationParam(
            name = currentState.scheduleName.trim(),
            title = currentState.title.trim(),
            body = currentState.body.trim(),
            userIds = userIds,
            role = role,
            educationalStageId = educationalStageId,
            dataPayload = payloadMap,
            recurrenceType = currentState.recurrenceType,
            intervalValue = intervalValue,
            sendTime = currentState.sendTime,
            daysOfWeek = currentState.selectedDaysOfWeek.toList(),
            daysOfMonth = currentState.selectedDaysOfMonth.sorted(),
            startDate = currentState.startDate,
            endDate = currentState.endDate,
            active = currentState.isScheduleActive
        )

        val editingId = currentState.editingScheduledId
        tryToCall(
            onStart = { updateState { copy(actionButtonState = AppButtonState.Loading, isSuccessBannerVisible = false) } },
            block = {
                if (editingId != null) {
                    notificationRepository.updateScheduledNotification(editingId, param)
                } else {
                    notificationRepository.createScheduledNotification(param)
                }
            },
            onSuccess = {
                if (editingId != null) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.scheduled_notification_saved_successfully),
                        isSuccess = true
                    )
                    popBackStack(SCHEDULED_NOTIFICATION_SAVED to true)
                } else {
                    updateState { copy(isSuccessBannerVisible = true) }
                }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_scheduled_notification),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(actionButtonState = AppButtonState.Enabled) } }
        )
    }

    override fun onDismissSuccessBanner() {
        updateState { copy(isSuccessBannerVisible = false) }
    }

    companion object {
        const val SCHEDULED_NOTIFICATION_SAVED = "scheduled_notification_saved"
    }
}
