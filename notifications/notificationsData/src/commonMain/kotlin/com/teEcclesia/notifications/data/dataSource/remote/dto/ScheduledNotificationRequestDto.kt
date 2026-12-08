package com.teEcclesia.notifications.data.dataSource.remote.dto

import com.teEcclesia.notifications.domain.model.NotificationRecurrenceType
import com.teEcclesia.notifications.domain.model.ScheduledNotificationParam
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduledNotificationRequestDto(
    @SerialName("name")
    val name: String,
    @SerialName("title")
    val title: String,
    @SerialName("body")
    val body: String,
    @SerialName("userIds")
    val userIds: List<String>?,
    @SerialName("role")
    val role: UserRole?,
    @SerialName("educationalStageId")
    val educationalStageId: Long?,
    @SerialName("dataPayload")
    val dataPayload: Map<String, String>?,
    @SerialName("recurrenceType")
    val recurrenceType: NotificationRecurrenceType,
    @SerialName("intervalValue")
    val intervalValue: Int,
    @SerialName("sendTime")
    val sendTime: String,
    @SerialName("daysOfWeek")
    val daysOfWeek: List<String>,
    @SerialName("daysOfMonth")
    val daysOfMonth: List<Int>,
    @SerialName("startDate")
    val startDate: String?,
    @SerialName("endDate")
    val endDate: String?,
    @SerialName("active")
    val active: Boolean
)

fun ScheduledNotificationParam.toDto(): ScheduledNotificationRequestDto {
    val formattedTime = "${sendTime.hour.toString().padStart(2, '0')}:${sendTime.minute.toString().padStart(2, '0')}:00"
    return ScheduledNotificationRequestDto(
        name = name,
        title = title,
        body = body,
        userIds = userIds,
        role = role,
        educationalStageId = educationalStageId,
        dataPayload = dataPayload,
        recurrenceType = recurrenceType,
        intervalValue = intervalValue,
        sendTime = formattedTime,
        daysOfWeek = daysOfWeek.map { it.name },
        daysOfMonth = daysOfMonth,
        startDate = startDate?.toString(),
        endDate = endDate?.toString(),
        active = active
    )
}
