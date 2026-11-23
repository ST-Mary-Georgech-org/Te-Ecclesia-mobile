package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeaconsSchoolLevelExamCountDto(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("examCount")
    val examCount: Long
)

fun DeaconsSchoolLevelExamCountDto.toDomain() = DeaconsSchoolLevelWithExamCount(
    id = id,
    name = name,
    examCount = examCount
)

