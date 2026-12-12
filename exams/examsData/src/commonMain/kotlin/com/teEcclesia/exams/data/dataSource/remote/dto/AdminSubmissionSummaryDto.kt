package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.model.AppFlavor
import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminSubmissionSummaryDto(
    @SerialName("attemptId")
    val attemptId: String,
    @SerialName("studentId")
    val studentId: String,
    @SerialName("studentName")
    val studentName: String,
    @SerialName("studentImageUrl")
    val studentImageUrl: String?,
    @SerialName("submittedAt")
    val submittedAt: String,
    @SerialName("gradingStatus")
    val gradingStatus: SubmissionGradingStatus,
    @SerialName("autoGradedScore")
    val autoGradedScore: Double,
    @SerialName("manualGradedScore")
    val manualGradedScore: Double?,
    @SerialName("totalScore")
    val totalScore: Double?,
    @SerialName("maxPossibleScore")
    val maxPossibleScore: Double,
    @SerialName("pendingManualQuestionsCount")
    val pendingManualQuestionsCount: Int,
    @SerialName("appFlavor")
    val appFlavor: AppFlavor,
    @SerialName("submissionReason")
    val submissionReason: ExamSubmissionReason,
    @SerialName("examResourceUrl")
    val examResourceUrl: String? = null,
    @SerialName("resourceLinkOpenedAt")
    val resourceLinkOpenedAt: String? = null,
    @SerialName("resourceLinkCopiedAt")
    val resourceLinkCopiedAt: String? = null
)

fun AdminSubmissionSummaryDto.toDomain() = AdminSubmissionSummary(
    attemptId = attemptId,
    studentId = studentId,
    studentName = studentName,
    studentImageUrl = studentImageUrl?.ifEmpty { null },
    submittedAt = submittedAt.toLocalDateTimeOrDefault(),
    gradingStatus = gradingStatus,
    autoGradedScore = autoGradedScore,
    manualGradedScore = manualGradedScore,
    totalScore = totalScore,
    maxPossibleScore = maxPossibleScore,
    pendingManualQuestionsCount = pendingManualQuestionsCount,
    appFlavor = appFlavor,
    submissionReason = submissionReason,
    examResourceUrl = examResourceUrl?.ifEmpty { null },
    resourceLinkOpenedAt = resourceLinkOpenedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    resourceLinkCopiedAt = resourceLinkCopiedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault()
)
