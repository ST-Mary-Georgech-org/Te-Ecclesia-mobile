package com.teEcclesia.notifications.presentation.screen.adminSend

import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.identity.domain.model.attendance.AttendeeUserPreview
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_roles
import teecclesia.designsystem.generated.resources.day_fri_short
import teecclesia.designsystem.generated.resources.day_mon_short
import teecclesia.designsystem.generated.resources.day_sat_short
import teecclesia.designsystem.generated.resources.day_sun_short
import teecclesia.designsystem.generated.resources.day_thu_short
import teecclesia.designsystem.generated.resources.day_tue_short
import teecclesia.designsystem.generated.resources.day_wed_short
import teecclesia.designsystem.generated.resources.notification_mode_immediate
import teecclesia.designsystem.generated.resources.notification_mode_scheduled
import teecclesia.designsystem.generated.resources.recurrence_daily
import teecclesia.designsystem.generated.resources.recurrence_hourly
import teecclesia.designsystem.generated.resources.recurrence_monthly
import teecclesia.designsystem.generated.resources.recurrence_weekly
import teecclesia.designsystem.generated.resources.role_admin
import teecclesia.designsystem.generated.resources.role_guest
import teecclesia.designsystem.generated.resources.role_khadem
import teecclesia.designsystem.generated.resources.role_makhdoom
import teecclesia.designsystem.generated.resources.role_parent
import teecclesia.designsystem.generated.resources.role_priest
import teecclesia.designsystem.generated.resources.specific_users
import teecclesia.designsystem.generated.resources.target_group

data class AdminSendNotificationUiState(
    val editingScheduledId: Long? = null,
    val isLoadingSchedule: Boolean = false,
    val sendMode: NotificationSendMode = NotificationSendMode.IMMEDIATE,
    val scheduleName: String = "",
    val scheduleNameError: UiText? = null,
    val recurrenceType: NotificationRecurrenceType = NotificationRecurrenceType.DAILY,
    val intervalText: String = "1",
    val intervalError: UiText? = null,
    val sendTime: LocalTime = LocalTime(9, 0),
    val isSendTimePickerVisible: Boolean = false,
    val selectedDaysOfWeek: Set<DayOfWeek> = setOf(DayOfWeek.SUNDAY),
    val selectedDaysOfMonth: Set<Int> = setOf(1),
    val isDaysOfMonthSheetVisible: Boolean = false,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val isStartDatePickerVisible: Boolean = false,
    val isEndDatePickerVisible: Boolean = false,
    val isScheduleActive: Boolean = true,
    val scheduleError: UiText? = null,
    val title: String = "",
    val titleError: UiText? = null,
    val body: String = "",
    val bodyError: UiText? = null,
    val targetMode: RecipientTargetMode = RecipientTargetMode.SPECIFIC_USERS,
    val userSearchQuery: String = "",
    val suggestedUsers: List<AttendeeUserPreview> = emptyList(),
    val isSearchingSuggestions: Boolean = false,
    val isSuggestionsDropdownVisible: Boolean = false,
    val selectedUsers: List<AttendeeUserPreview> = emptyList(),
    val selectedRole: UserRole? = null,
    val isRoleDropdownExpanded: Boolean = false,
    val educationalStages: List<LookupResponse> = emptyList(),
    val selectedEducationalStage: LookupResponse? = null,
    val isStageSheetVisible: Boolean = false,
    val isLoadingStages: Boolean = false,
    val isStageLoadFailed: Boolean = false,
    val payloadItems: List<PayloadItemUiState> = emptyList(),
    val isPayloadExpanded: Boolean = false,
    val actionButtonState: AppButtonState = AppButtonState.Enabled,
    val isSuccessBannerVisible: Boolean = false
)

fun NotificationSendMode.toDisplayTitle(): StringResource = when (this) {
    NotificationSendMode.IMMEDIATE -> Res.string.notification_mode_immediate
    NotificationSendMode.SCHEDULED -> Res.string.notification_mode_scheduled
}

fun NotificationRecurrenceType.toDisplayTitle(): StringResource = when (this) {
    NotificationRecurrenceType.HOURLY -> Res.string.recurrence_hourly
    NotificationRecurrenceType.DAILY -> Res.string.recurrence_daily
    NotificationRecurrenceType.WEEKLY -> Res.string.recurrence_weekly
    NotificationRecurrenceType.MONTHLY -> Res.string.recurrence_monthly
}

fun DayOfWeek.toShortDisplayTitle(): StringResource = when (this) {
    DayOfWeek.MONDAY -> Res.string.day_mon_short
    DayOfWeek.TUESDAY -> Res.string.day_tue_short
    DayOfWeek.WEDNESDAY -> Res.string.day_wed_short
    DayOfWeek.THURSDAY -> Res.string.day_thu_short
    DayOfWeek.FRIDAY -> Res.string.day_fri_short
    DayOfWeek.SATURDAY -> Res.string.day_sat_short
    DayOfWeek.SUNDAY -> Res.string.day_sun_short
}

fun RecipientTargetMode.toDisplayTitle(): StringResource = when (this) {
    RecipientTargetMode.SPECIFIC_USERS -> Res.string.specific_users
    RecipientTargetMode.TARGET_GROUP -> Res.string.target_group
}

fun UserRole?.toRoleDisplayTitle(): StringResource = when (this) {
    null -> Res.string.all_roles
    UserRole.ADMIN -> Res.string.role_admin
    UserRole.KHADEM -> Res.string.role_khadem
    UserRole.MAKHDOOM -> Res.string.role_makhdoom
    UserRole.PARENT -> Res.string.role_parent
    UserRole.KAHEN -> Res.string.role_priest
    UserRole.GUEST -> Res.string.role_guest
}

val AdminSendNotificationUiState.isEducationalStageVisible: Boolean
    get() = selectedRole == null || selectedRole == UserRole.KHADEM || selectedRole == UserRole.MAKHDOOM

