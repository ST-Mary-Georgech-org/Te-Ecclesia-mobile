package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParsedManualGradeImportItemDto(
    @SerialName("rowNumber")
    val rowNumber: Int,
    @SerialName("answerId")
    val answerId: Long? = null,
    @SerialName("studentCode")
    val studentCode: String? = null,
    @SerialName("studentName")
    val studentName: String? = null,
    @SerialName("questionOrder")
    val questionOrder: Int? = null,
    @SerialName("questionType")
    val questionType: QuestionType? = null,
    @SerialName("questionText")
    val questionText: String? = null,
    @SerialName("answerPreview")
    val answerPreview: String? = null,
    @SerialName("fileUrl")
    val fileUrl: String? = null,
    @SerialName("fileName")
    val fileName: String? = null,
    @SerialName("fileMimeType")
    val fileMimeType: String? = null,
    @SerialName("audioDurationSeconds")
    val audioDurationSeconds: Int? = null,
    @SerialName("maxPoints")
    val maxPoints: Double? = null,
    @SerialName("currentEarnedPoints")
    val currentEarnedPoints: Double? = null,
    @SerialName("newEarnedPoints")
    val newEarnedPoints: Double? = null,
    @SerialName("currentFeedback")
    val currentFeedback: String? = null,
    @SerialName("newFeedback")
    val newFeedback: String? = null,
    @SerialName("valid")
    val valid: Boolean,
    @SerialName("errors")
    val errors: List<String> = emptyList(),
    @SerialName("warnings")
    val warnings: List<String> = emptyList()
)

fun ParsedManualGradeImportItemDto.toDomain() = ParsedManualGradeImportItem(
    rowNumber = rowNumber,
    answerId = answerId,
    studentCode = studentCode,
    studentName = studentName,
    questionOrder = questionOrder,
    questionType = questionType,
    questionText = questionText,
    answerPreview = answerPreview,
    fileUrl = fileUrl,
    fileName = fileName,
    fileMimeType = fileMimeType,
    audioDurationSeconds = audioDurationSeconds,
    maxPoints = maxPoints,
    currentEarnedPoints = currentEarnedPoints,
    newEarnedPoints = newEarnedPoints,
    currentFeedback = currentFeedback,
    newFeedback = newFeedback,
    valid = valid,
    errors = errors,
    warnings = warnings
)
