package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminExamSubmissionsPage
import com.teEcclesia.shared.data.dataSource.remote.dto.BasePagedData
import com.teEcclesia.shared.data.dataSource.remote.dto.toPagedData
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminExamSubmissionsResponseDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("examTitle")
    val examTitle: String,
    @SerialName("totalScore")
    val totalScore: Double,
    @SerialName("totalSubmissions")
    val totalSubmissions: Long,
    @SerialName("pendingReviewCount")
    val pendingReviewCount: Long,
    @SerialName("gradedCount")
    val gradedCount: Long,
    @SerialName("submissions")
    val submissions: BasePagedData<AdminSubmissionSummaryDto>
)

fun AdminExamSubmissionsResponseDto.toDomain() = AdminExamSubmissionsPage(
    examId = examId,
    examTitle = examTitle,
    totalScore = totalScore,
    totalSubmissions = totalSubmissions,
    pendingReviewCount = pendingReviewCount,
    gradedCount = gradedCount,
    submissions = submissions.toPagedData { it.toDomain() }
)
