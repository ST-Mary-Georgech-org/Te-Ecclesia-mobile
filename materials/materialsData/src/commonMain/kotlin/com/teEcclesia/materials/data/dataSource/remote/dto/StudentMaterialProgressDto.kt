package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.StudentMaterialProgress
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentMaterialProgressDto(
    @SerialName("totalMaterials")
    val totalMaterials: Int,
    @SerialName("studiedMaterials")
    val studiedMaterials: Int,
    @SerialName("progressPercent")
    val progressPercent: Double,
    @SerialName("topics")
    val topics: List<TopicProgressDto>
)

fun StudentMaterialProgressDto.toDomain(): StudentMaterialProgress {
    return StudentMaterialProgress(
        totalMaterials = totalMaterials,
        studiedMaterials = studiedMaterials,
        progressPercent = progressPercent,
        topics = topics.map { it.toDomain() }
    )
}
