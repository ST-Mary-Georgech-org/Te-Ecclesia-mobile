package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class MaterialActivityLog(
    val id: Long,
    val materialId: Long,
    val materialTitle: String,
    val levelId: Long,
    val actorUserId: String,
    val actorName: String,
    val action: MaterialActivityAction,
    val details: String?,
    val createdAt: LocalDateTime
)
