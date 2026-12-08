package com.teEcclesia.identity.data.model.attendance

import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.shared.domain.utils.parseTimeOrDefault
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ServiceEventSearchItemDto(
    @SerialName("id")
    val id: Long,
    @SerialName("serviceId")
    val serviceId: Long,
    @SerialName("serviceName")
    val serviceName: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("eventDate")
    val eventDate: String,
    @SerialName("startTime")
    val startTime: String,
    @SerialName("endTime")
    val endTime: String,
    @SerialName("attendeeCount")
    val attendeeCount: Long? = 0L
)

fun ServiceEventSearchItemDto.toDomain(): ServiceEventSearchItem {
    return ServiceEventSearchItem(
        id = id,
        serviceId = serviceId,
        serviceName = serviceName,
        name = name?.ifEmpty { null },
        eventDate = eventDate.toLocalDateTimeOrDefault().date,
        startTime = parseTimeOrDefault(startTime),
        endTime = parseTimeOrDefault(endTime),
        attendeeCount = attendeeCount ?: 0L
    )
}
