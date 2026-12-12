package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AttemptEntrySource
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GradebookStudentDto(
    @SerialName("studentId")
    val studentId: String,
    @SerialName("studentName")
    val studentName: String,
    @SerialName("studentCode")
    val studentCode: String?,
    @SerialName("deaconsYearName")
    val deaconsYearName: String?,
    @SerialName("status")
    val status: GradebookStudentStatus,
    @SerialName("attemptId")
    val attemptId: String?,
    @SerialName("entrySource")
    val entrySource: AttemptEntrySource?,
    @SerialName("score")
    val score: Double?,
    @SerialName("maxScore")
    val maxScore: Double,
    @SerialName("percentage")
    val percentage: Double?,
    @SerialName("passed")
    val passed: Boolean?,
    @SerialName("graderNotes")
    val graderNotes: String?,
    @SerialName("submittedAt")
    val submittedAt: String?,
    @SerialName("gradedAt")
    val gradedAt: String?,
    @SerialName("gradedByName")
    val gradedByName: String?,
    @SerialName("examResourceUrl")
    val examResourceUrl: String? = null,
    @SerialName("resourceLinkOpenedAt")
    val resourceLinkOpenedAt: String? = null,
    @SerialName("resourceLinkCopiedAt")
    val resourceLinkCopiedAt: String? = null
)

fun GradebookStudentDto.toDomain() = GradebookStudent(
    studentId = studentId,
    studentName = studentName,
    studentCode = studentCode?.ifEmpty { null },
    deaconsYearName = deaconsYearName?.ifEmpty { null },
    status = status,
    attemptId = attemptId?.ifEmpty { null },
    entrySource = entrySource,
    score = score,
    maxScore = maxScore,
    percentage = percentage,
    passed = passed,
    graderNotes = graderNotes?.ifEmpty { null },
    submittedAt = submittedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    gradedAt = gradedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    gradedByName = gradedByName?.ifEmpty { null },
    examResourceUrl = examResourceUrl?.ifEmpty { null },
    resourceLinkOpenedAt = resourceLinkOpenedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    resourceLinkCopiedAt = resourceLinkCopiedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault()
)
