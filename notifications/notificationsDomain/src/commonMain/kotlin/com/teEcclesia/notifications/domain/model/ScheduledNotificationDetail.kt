package com.teEcclesia.notifications.domain.model

import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

data class ScheduledNotificationDetail(
    val id: Long,
    val name: String,
    val title: String,
    val body: String,
    val recurrenceType: NotificationRecurrenceType,
    val intervalValue: Int,
    val sendTime: LocalTime,
    val daysOfWeek: List<DayOfWeek>,
    val daysOfMonth: List<Int>,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val active: Boolean,
    val nextRunAt: LocalDateTime?,
    val lastSentAt: LocalDateTime?,
    val targetRole: UserRole?,
    val educationalStageId: Long?,
    val educationalStageName: String?,
    val targetUsers: List<ScheduledNotificationTargetUser>,
    val dataPayload: Map<String, String>
)
