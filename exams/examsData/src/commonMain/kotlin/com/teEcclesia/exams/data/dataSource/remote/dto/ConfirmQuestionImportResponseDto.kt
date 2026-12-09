package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ConfirmQuestionImportResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmQuestionImportResponseDto(
    @SerialName("importedCount")
    val importedCount: Int,
    @SerialName("createdTopicsCount")
    val createdTopicsCount: Int,
    @SerialName("createdLessonsCount")
    val createdLessonsCount: Int,
    @SerialName("questionIds")
    val questionIds: List<Long>
)

fun ConfirmQuestionImportResponseDto.toDomain() = ConfirmQuestionImportResult(
    importedCount = importedCount,
    createdTopicsCount = createdTopicsCount,
    createdLessonsCount = createdLessonsCount,
    questionIds = questionIds
)
