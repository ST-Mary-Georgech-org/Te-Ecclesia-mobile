package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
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
    @SerialName("questionText")
    val questionText: String? = null,
    @SerialName("answerPreview")
    val answerPreview: String? = null,
    @SerialName("maxPoints")
    val maxPoints: Double? = null,
    @SerialName("currentEarnedPoints")
    val currentEarnedPoints: Double? = null,
    @SerialName("newEarnedPoints")
    val newEarnedPoints: Double? = null,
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
    questionText = questionText,
    answerPreview = answerPreview,
    maxPoints = maxPoints,
    currentEarnedPoints = currentEarnedPoints,
    newEarnedPoints = newEarnedPoints,
    valid = valid,
    errors = errors,
    warnings = warnings
)
