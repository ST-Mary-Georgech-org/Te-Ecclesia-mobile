package com.teEcclesia.identity.domain.model.attendance

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class ServiceEventSearchItem(
    val id: Long,
    val serviceId: Long,
    val serviceName: String,
    val name: String?,
    val eventDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val attendeeCount: Long
)
