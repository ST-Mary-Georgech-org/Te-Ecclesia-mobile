package com.teEcclesia.notifications.domain.model

import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class ScheduledNotificationParam(
    val name: String,
    val title: String,
    val body: String,
    val userIds: List<String>?,
    val role: UserRole?,
    val educationalStageId: Long?,
    val dataPayload: Map<String, String>?,
    val recurrenceType: NotificationRecurrenceType,
    val intervalValue: Int,
    val sendTime: LocalTime,
    val daysOfWeek: List<DayOfWeek>,
    val daysOfMonth: List<Int>,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val active: Boolean
)
