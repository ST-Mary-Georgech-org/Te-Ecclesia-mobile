package com.teEcclesia.identity.domain.model.attendance

import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.datetime.LocalDate

data class AttendanceExportParam(
    val scope: AttendanceExportScope,
    val serviceId: Long?,
    val eventIds: List<Long>?,
    val fromDate: LocalDate?,
    val toDate: LocalDate?,
    val audience: AttendanceExportAudience,
    val roles: List<UserRole>?,
    val educationalStageIds: List<Long>?,
    val educationalYearIds: List<Long>?
)
