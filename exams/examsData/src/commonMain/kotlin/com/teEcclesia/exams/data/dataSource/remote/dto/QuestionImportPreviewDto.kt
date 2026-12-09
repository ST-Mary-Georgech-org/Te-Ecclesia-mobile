package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.QuestionImportPreview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuestionImportPreviewDto(
    @SerialName("totalRows")
    val totalRows: Int,
    @SerialName("validCount")
    val validCount: Int,
    @SerialName("invalidCount")
    val invalidCount: Int,
    @SerialName("newTopicsToCreate")
    val newTopicsToCreate: List<String>,
    @SerialName("newLessonsToCreate")
    val newLessonsToCreate: List<NewLessonPreviewDto>,
    @SerialName("items")
    val items: List<ParsedImportQuestionItemDto>
)

fun QuestionImportPreviewDto.toDomain() = QuestionImportPreview(
    totalRows = totalRows,
    validCount = validCount,
    invalidCount = invalidCount,
    newTopicsToCreate = newTopicsToCreate,
    newLessonsToCreate = newLessonsToCreate.map { it.toDomain() },
    items = items.map { it.toDomain() }
)
