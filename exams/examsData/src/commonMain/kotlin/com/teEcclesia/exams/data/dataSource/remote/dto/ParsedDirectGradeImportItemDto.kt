package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParsedDirectGradeImportItemDto(
    @SerialName("rowNumber")
    val rowNumber: Int,
    @SerialName("studentId")
    val studentId: String?,
    @SerialName("studentCode")
    val studentCode: String,
    @SerialName("studentName")
    val studentName: String?,
    @SerialName("deaconsYearName")
    val deaconsYearName: String?,
    @SerialName("score")
    val score: Double?,
    @SerialName("absent")
    val absent: Boolean,
    @SerialName("notes")
    val notes: String?,
    @SerialName("existingScore")
    val existingScore: Double?,
    @SerialName("existingAbsent")
    val existingAbsent: Boolean,
    @SerialName("valid")
    val valid: Boolean,
    @SerialName("errors")
    val errors: List<String>,
    @SerialName("warnings")
    val warnings: List<String>
)

fun ParsedDirectGradeImportItemDto.toDomain() = ParsedDirectGradeImportItem(
    rowNumber = rowNumber,
    studentId = studentId?.ifEmpty { null },
    studentCode = studentCode,
    studentName = studentName?.ifEmpty { null },
    deaconsYearName = deaconsYearName?.ifEmpty { null },
    score = score,
    absent = absent,
    notes = notes?.ifEmpty { null },
    existingScore = existingScore,
    existingAbsent = existingAbsent,
    valid = valid,
    errors = errors,
    warnings = warnings
)
