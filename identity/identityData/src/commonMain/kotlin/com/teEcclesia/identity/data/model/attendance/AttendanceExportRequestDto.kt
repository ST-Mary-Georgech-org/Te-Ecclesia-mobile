package com.teEcclesia.identity.data.model.attendance

import com.teEcclesia.identity.domain.model.attendance.AttendanceExportAudience
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportParam
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportScope
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AttendanceExportRequestDto(
    @SerialName("scope")
    val scope: AttendanceExportScope,
    @SerialName("serviceId")
    val serviceId: Long?,
    @SerialName("eventIds")
    val eventIds: List<Long>?,
    @SerialName("fromDate")
    val fromDate: String?,
    @SerialName("toDate")
    val toDate: String?,
    @SerialName("audience")
    val audience: AttendanceExportAudience,
    @SerialName("roles")
    val roles: List<UserRole>?,
    @SerialName("educationalStageIds")
    val educationalStageIds: List<Long>?,
    @SerialName("educationalYearIds")
    val educationalYearIds: List<Long>?
)

fun AttendanceExportParam.toDto() = AttendanceExportRequestDto(
    scope = scope,
    serviceId = serviceId,
    eventIds = eventIds,
    fromDate = fromDate?.toString(),
    toDate = toDate?.toString(),
    audience = audience,
    roles = roles,
    educationalStageIds = educationalStageIds,
    educationalYearIds = educationalYearIds
)
