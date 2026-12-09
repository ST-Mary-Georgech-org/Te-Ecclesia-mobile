package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.DirectGradeEntryParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DirectGradeEntryRequestDto(
    @SerialName("studentId")
    val studentId: String,
    @SerialName("score")
    val score: Double?,
    @SerialName("absent")
    val absent: Boolean,
    @SerialName("notes")
    val notes: String?
)

fun DirectGradeEntryParam.toDto() = DirectGradeEntryRequestDto(
    studentId = studentId,
    score = score,
    absent = absent,
    notes = notes?.ifEmpty { null }
)
