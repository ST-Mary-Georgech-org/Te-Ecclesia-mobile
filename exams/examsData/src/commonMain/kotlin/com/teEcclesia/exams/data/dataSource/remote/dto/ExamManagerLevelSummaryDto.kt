package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamManagerLevelSummary
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExamManagerLevelSummaryDto(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String
)

fun ExamManagerLevelSummaryDto.toDomain() = ExamManagerLevelSummary(
    id = id,
    name = name
)
