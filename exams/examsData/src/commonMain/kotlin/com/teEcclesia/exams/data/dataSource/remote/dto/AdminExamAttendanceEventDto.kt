package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminExamAttendanceEvent
import com.teEcclesia.shared.domain.utils.parseTimeOrDefault
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminExamAttendanceEventDto(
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
    val endTime: String
)

fun AdminExamAttendanceEventDto.toDomain() = AdminExamAttendanceEvent(
    id = id,
    serviceId = serviceId,
    serviceName = serviceName,
    name = name?.ifEmpty { null },
    eventDate = eventDate.toLocalDateTimeOrDefault().date,
    startTime = parseTimeOrDefault(startTime),
    endTime = parseTimeOrDefault(endTime)
)
