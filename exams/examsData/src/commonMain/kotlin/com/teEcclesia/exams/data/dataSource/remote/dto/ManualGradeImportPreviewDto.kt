package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ManualGradeImportPreview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ManualGradeImportPreviewDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("totalRows")
    val totalRows: Int,
    @SerialName("validCount")
    val validCount: Int,
    @SerialName("invalidCount")
    val invalidCount: Int,
    @SerialName("skippedEmptyRowsCount")
    val skippedEmptyRowsCount: Int,
    @SerialName("unchangedCount")
    val unchangedCount: Int,
    @SerialName("overwriteWarningCount")
    val overwriteWarningCount: Int,
    @SerialName("items")
    val items: List<ParsedManualGradeImportItemDto>
)

fun ManualGradeImportPreviewDto.toDomain() = ManualGradeImportPreview(
    examId = examId,
    totalRows = totalRows,
    validCount = validCount,
    invalidCount = invalidCount,
    skippedEmptyRowsCount = skippedEmptyRowsCount,
    unchangedCount = unchangedCount,
    overwriteWarningCount = overwriteWarningCount,
    items = items.map { it.toDomain() }
)
