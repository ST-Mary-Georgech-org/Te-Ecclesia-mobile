package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.SubmitAnswerParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubmitAnswerRequestDto(
    @SerialName("questionId")
    val questionId: Long,
    @SerialName("answerText")
    val answerText: String?,
    @SerialName("selectedBoolean")
    val selectedBoolean: Boolean?,
    @SerialName("selectedOptionIds")
    val selectedOptionIds: List<Long>?,
    @SerialName("matchedPairs")
    val matchedPairs: List<SubmitMatchedPairRequestDto>?,
    @SerialName("orderedOptionIds")
    val orderedOptionIds: List<Long>?,
    @SerialName("blankAnswers")
    val blankAnswers: List<SubmitBlankAnswerRequestDto>?,
    @SerialName("fileUrl")
    val fileUrl: String?,
    @SerialName("fileName")
    val fileName: String?,
    @SerialName("fileMimeType")
    val fileMimeType: String?,
    @SerialName("fileSizeBytes")
    val fileSizeBytes: Long?,
    @SerialName("audioDurationSeconds")
    val audioDurationSeconds: Int?
)

fun SubmitAnswerParam.toDto() = SubmitAnswerRequestDto(
    questionId = questionId,
    answerText = answerText?.ifEmpty { null },
    selectedBoolean = selectedBoolean,
    selectedOptionIds = selectedOptionIds,
    matchedPairs = matchedPairs?.map { it.toDto() },
    orderedOptionIds = orderedOptionIds,
    blankAnswers = blankAnswers?.map { it.toDto() },
    fileUrl = fileUrl?.ifEmpty { null },
    fileName = fileName?.ifEmpty { null },
    fileMimeType = fileMimeType?.ifEmpty { null },
    fileSizeBytes = fileSizeBytes,
    audioDurationSeconds = audioDurationSeconds
)
