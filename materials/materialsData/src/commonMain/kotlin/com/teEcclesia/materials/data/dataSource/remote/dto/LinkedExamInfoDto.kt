package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.materials.domain.model.LinkedExamInfo
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LinkedExamInfoDto(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("examType")
    val examType: ExamType,
    @SerialName("status")
    val status: StudentExamStatus?,
    @SerialName("hasInProgressAttempt")
    val hasInProgressAttempt: Boolean,
    @SerialName("canViewDetailedReview")
    val canViewDetailedReview: Boolean,
    @SerialName("startAt")
    val startAt: String?,
    @SerialName("endAt")
    val endAt: String?,
    @SerialName("totalScore")
    val totalScore: Double?,
    @SerialName("studentScore")
    val studentScore: Double?
)

fun LinkedExamInfoDto.toDomain(): LinkedExamInfo {
    return LinkedExamInfo(
        id = id,
        title = title,
        examType = examType,
        status = status,
        hasInProgressAttempt = hasInProgressAttempt,
        canViewDetailedReview = canViewDetailedReview,
        startAt = startAt?.toLocalDateTimeOrDefault(),
        endAt = endAt?.toLocalDateTimeOrDefault(),
        totalScore = totalScore,
        studentScore = studentScore
    )
}
