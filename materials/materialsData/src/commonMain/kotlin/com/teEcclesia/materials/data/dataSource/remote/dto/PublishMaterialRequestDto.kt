package com.teEcclesia.materials.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublishMaterialRequestDto(
    @SerialName("notifyStudents")
    val notifyStudents: Boolean
)
