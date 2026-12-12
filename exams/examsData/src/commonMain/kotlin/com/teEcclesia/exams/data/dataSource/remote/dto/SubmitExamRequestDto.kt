package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.SubmitExamParam
import com.teEcclesia.shared.domain.utils.toUtcInstant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitExamRequestDto(
    @SerialName("answers")
    val answers: List<SubmitAnswerRequestDto>,
    @SerialName("submissionReason")
    val submissionReason: ExamSubmissionReason,
    @SerialName("submittedAt")
    val submittedAt: String?,
    @SerialName("resourceLinkOpenedAt")
    val resourceLinkOpenedAt: String?,
    @SerialName("resourceLinkCopiedAt")
    val resourceLinkCopiedAt: String?
)

fun SubmitExamParam.toDto() = SubmitExamRequestDto(
    answers = answers.map { it.toDto() },
    submissionReason = submissionReason,
    submittedAt = submittedAt?.toUtcInstant()?.toString(),
    resourceLinkOpenedAt = resourceLinkOpenedAt?.toUtcInstant()?.toString(),
    resourceLinkCopiedAt = resourceLinkCopiedAt?.toUtcInstant()?.toString()
)

