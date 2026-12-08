package com.teEcclesia.exams.data.dataSource.local

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocalExamAnswerDto(
    @SerialName("questionId")
    val questionId: Long,
    @SerialName("text")
    val text: String,
    @SerialName("selectedBoolean")
    val selectedBoolean: Boolean?,
    @SerialName("selectedOptionIds")
    val selectedOptionIds: List<Long>,
    @SerialName("matchedPairs")
    val matchedPairs: Map<Long, String>,
    @SerialName("orderedOptionIds")
    val orderedOptionIds: List<Long>,
    @SerialName("blankAnswers")
    val blankAnswers: Map<Int, String>,
    @SerialName("uploadedFileRelativePath")
    val uploadedFileRelativePath: String?,
    @SerialName("uploadedFileUrl")
    val uploadedFileUrl: String?,
    @SerialName("uploadedFileName")
    val uploadedFileName: String?,
    @SerialName("uploadedFileMimeType")
    val uploadedFileMimeType: String?,
    @SerialName("uploadedFileSizeBytes")
    val uploadedFileSizeBytes: Long?,
    @SerialName("audioDurationSeconds")
    val audioDurationSeconds: Int?,
    @SerialName("pendingMedia")
    val pendingMedia: LocalPendingMediaDto?
)
