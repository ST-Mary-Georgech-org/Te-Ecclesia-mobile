package com.teEcclesia.materials.domain.model

data class StudentMaterialProgress(
    val totalMaterials: Int,
    val studiedMaterials: Int,
    val progressPercent: Double,
    val topics: List<TopicProgress>
)
