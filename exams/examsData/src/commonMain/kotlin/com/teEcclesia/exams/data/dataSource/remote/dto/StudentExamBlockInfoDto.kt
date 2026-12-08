package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamBlockReason
import com.teEcclesia.exams.domain.model.StudentExamBlockInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentExamBlockInfoDto(
    @SerialName("reason")
    val reason: ExamBlockReason,
    @SerialName("requiredAttendancePercentage")
    val requiredAttendancePercentage: Int? = null,
    @SerialName("actualAttendancePercentage")
    val actualAttendancePercentage: Int? = null,
    @SerialName("attendedEventsCount")
    val attendedEventsCount: Int? = null,
    @SerialName("requiredEventsCount")
    val requiredEventsCount: Int? = null
)

fun StudentExamBlockInfoDto.toDomain() = StudentExamBlockInfo(
    reason = reason,
    requiredAttendancePercentage = requiredAttendancePercentage,
    actualAttendancePercentage = actualAttendancePercentage,
    attendedEventsCount = attendedEventsCount,
    requiredEventsCount = requiredEventsCount
)
