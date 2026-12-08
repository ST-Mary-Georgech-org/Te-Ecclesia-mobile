package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class AdminExamAttendanceEvent(
    val id: Long,
    val serviceId: Long,
    val serviceName: String,
    val name: String?,
    val eventDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime
)
