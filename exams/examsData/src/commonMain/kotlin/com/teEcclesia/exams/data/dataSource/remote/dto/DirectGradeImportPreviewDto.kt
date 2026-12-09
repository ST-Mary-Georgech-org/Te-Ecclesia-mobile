package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.DirectGradeImportPreview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DirectGradeImportPreviewDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("maxScore")
    val maxScore: Double,
    @SerialName("totalRows")
    val totalRows: Int,
    @SerialName("validCount")
    val validCount: Int,
    @SerialName("invalidCount")
    val invalidCount: Int,
    @SerialName("skippedEmptyRowsCount")
    val skippedEmptyRowsCount: Int,
    @SerialName("items")
    val items: List<ParsedDirectGradeImportItemDto>
)

fun DirectGradeImportPreviewDto.toDomain() = DirectGradeImportPreview(
    examId = examId,
    maxScore = maxScore,
    totalRows = totalRows,
    validCount = validCount,
    invalidCount = invalidCount,
    skippedEmptyRowsCount = skippedEmptyRowsCount,
    items = items.map { it.toDomain() }
)
