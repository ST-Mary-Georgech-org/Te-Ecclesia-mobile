package com.teEcclesia.exams.domain.model

data class SubmitAnswerParam(
    val questionId: Long,
    val answerText: String?,
    val selectedBoolean: Boolean?,
    val selectedOptionIds: List<Long>?,
    val matchedPairs: List<SubmitMatchedPairParam>?,
    val orderedOptionIds: List<Long>?,
    val blankAnswers: List<SubmitBlankAnswerParam>?,
    val fileUrl: String?,
    val fileName: String?,
    val fileMimeType: String?,
    val fileSizeBytes: Long?,
    val audioDurationSeconds: Int?
)
