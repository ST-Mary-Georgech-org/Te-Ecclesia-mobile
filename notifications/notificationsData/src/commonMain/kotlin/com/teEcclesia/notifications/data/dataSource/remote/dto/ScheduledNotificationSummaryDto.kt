package com.teEcclesia.notifications.data.dataSource.remote.dto

import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.notifications.domain.model.ScheduledNotificationSummary
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.utils.parseTimeOrDefault
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.datetime.DayOfWeek
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduledNotificationSummaryDto(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("title")
    val title: String,
    @SerialName("body")
    val body: String,
    @SerialName("recurrenceType")
    val recurrenceType: NotificationRecurrenceType,
    @SerialName("intervalValue")
    val intervalValue: Int,
    @SerialName("sendTime")
    val sendTime: String,
    @SerialName("daysOfWeek")
    val daysOfWeek: List<String> = emptyList(),
    @SerialName("daysOfMonth")
    val daysOfMonth: List<Int> = emptyList(),
    @SerialName("startDate")
    val startDate: String? = null,
    @SerialName("endDate")
    val endDate: String? = null,
    @SerialName("active")
    val active: Boolean,
    @SerialName("nextRunAt")
    val nextRunAt: String? = null,
    @SerialName("lastSentAt")
    val lastSentAt: String? = null,
    @SerialName("targetRole")
    val targetRole: UserRole? = null,
    @SerialName("educationalStageId")
    val educationalStageId: Long? = null,
    @SerialName("educationalStageName")
    val educationalStageName: String? = null,
    @SerialName("targetUserCount")
    val targetUserCount: Int = 0
)

fun ScheduledNotificationSummaryDto.toDomain() = ScheduledNotificationSummary(
    id = id,
    name = name,
    title = title,
    body = body,
    recurrenceType = recurrenceType,
    intervalValue = intervalValue,
    sendTime = parseTimeOrDefault(sendTime),
    daysOfWeek = daysOfWeek.mapNotNull { raw -> DayOfWeek.entries.firstOrNull { it.name == raw } },
    daysOfMonth = daysOfMonth,
    startDate = startDate?.toLocalDateTimeOrDefault()?.date,
    endDate = endDate?.toLocalDateTimeOrDefault()?.date,
    active = active,
    nextRunAt = nextRunAt?.toLocalDateTimeOrDefault(),
    lastSentAt = lastSentAt?.toLocalDateTimeOrDefault(),
    targetRole = targetRole,
    educationalStageId = educationalStageId,
    educationalStageName = educationalStageName?.ifEmpty { null },
    targetUserCount = targetUserCount
)
