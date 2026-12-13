package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialTargetYear
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialTargetYearDto(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String
)

fun MaterialTargetYearDto.toDomain(): MaterialTargetYear {
    return MaterialTargetYear(
        id = id,
        name = name
    )
}
