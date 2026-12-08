package com.teEcclesia.exams.domain.model

data class LocalExamAnswer(
    val questionId: Long,
    val text: String,
    val selectedBoolean: Boolean?,
    val selectedOptionIds: List<Long>,
    val matchedPairs: Map<Long, String>,
    val orderedOptionIds: List<Long>,
    val blankAnswers: Map<Int, String>,
    val uploadedFileRelativePath: String?,
    val uploadedFileUrl: String?,
    val uploadedFileName: String?,
    val uploadedFileMimeType: String?,
    val uploadedFileSizeBytes: Long?,
    val audioDurationSeconds: Int?,
    val pendingMedia: LocalPendingMedia?
)
