package com.teEcclesia.exams.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmManualGradeImportRequestDto(
    @SerialName("grades")
    val grades: List<ManualGradeImportItemRequestDto>
)
