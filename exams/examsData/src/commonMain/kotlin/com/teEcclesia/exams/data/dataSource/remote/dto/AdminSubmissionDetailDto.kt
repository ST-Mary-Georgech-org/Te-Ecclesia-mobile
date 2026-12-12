package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminSubmissionDetail
import com.teEcclesia.exams.domain.model.AppFlavor
import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminSubmissionDetailDto(
    @SerialName("attemptId")
    val attemptId: String,
    @SerialName("examId")
    val examId: Long,
    @SerialName("examTitle")
    val examTitle: String,
    @SerialName("studentId")
    val studentId: String,
    @SerialName("studentName")
    val studentName: String,
    @SerialName("studentImageUrl")
    val studentImageUrl: String?,
    @SerialName("appFlavor")
    val appFlavor: AppFlavor,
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
    @SerialName("gradedByName")
    val gradedByName: String?,
    @SerialName("gradedAt")
    val gradedAt: String?,
    @SerialName("isArchived")
    val isArchived: Boolean,
    @SerialName("archivedAt")
    val archivedAt: String?,
    @SerialName("archivedByName")
    val archivedByName: String?,
    @SerialName("submissionReason")
    val submissionReason: ExamSubmissionReason,
    @SerialName("examResourceUrl")
    val examResourceUrl: String? = null,
    @SerialName("resourceLinkOpenedAt")
    val resourceLinkOpenedAt: String? = null,
    @SerialName("resourceLinkCopiedAt")
    val resourceLinkCopiedAt: String? = null,
    @SerialName("answers")
    val answers: List<AdminSubmissionAnswerDetailDto>
)

fun AdminSubmissionDetailDto.toDomain() = AdminSubmissionDetail(
    attemptId = attemptId,
    examId = examId,
    examTitle = examTitle,
    studentId = studentId,
    studentName = studentName,
    studentImageUrl = studentImageUrl?.ifEmpty { null },
    appFlavor = appFlavor,
    submittedAt = submittedAt.toLocalDateTimeOrDefault(),
    gradingStatus = gradingStatus,
    autoGradedScore = autoGradedScore,
    manualGradedScore = manualGradedScore,
    totalScore = totalScore,
    maxPossibleScore = maxPossibleScore,
    gradedByName = gradedByName?.ifEmpty { null },
    gradedAt = gradedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    isArchived = isArchived,
    archivedAt = archivedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    archivedByName = archivedByName?.ifEmpty { null },
    submissionReason = submissionReason,
    examResourceUrl = examResourceUrl?.ifEmpty { null },
    resourceLinkOpenedAt = resourceLinkOpenedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    resourceLinkCopiedAt = resourceLinkCopiedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    answers = answers.map { it.toDomain() }
)
