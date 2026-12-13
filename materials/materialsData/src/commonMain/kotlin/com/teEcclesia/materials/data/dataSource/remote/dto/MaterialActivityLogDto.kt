package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialActivityAction
import com.teEcclesia.materials.domain.model.MaterialActivityLog
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialActivityLogDto(
    @SerialName("id")
    val id: Long,
    @SerialName("materialId")
    val materialId: Long,
    @SerialName("materialTitle")
    val materialTitle: String,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("actorUserId")
    val actorUserId: String,
    @SerialName("actorName")
    val actorName: String,
    @SerialName("action")
    val action: MaterialActivityAction,
    @SerialName("details")
    val details: String?,
    @SerialName("createdAt")
    val createdAt: String
)

fun MaterialActivityLogDto.toDomain(): MaterialActivityLog {
    return MaterialActivityLog(
        id = id,
        materialId = materialId,
        materialTitle = materialTitle,
        levelId = levelId,
        actorUserId = actorUserId,
        actorName = actorName,
        action = action,
        details = details,
        createdAt = createdAt.toLocalDateTimeOrDefault()
    )
}
