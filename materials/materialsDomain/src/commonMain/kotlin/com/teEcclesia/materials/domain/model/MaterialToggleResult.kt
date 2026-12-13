package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class MaterialToggleResult(
    val materialId: Long,
    val studied: Boolean,
    val bookmarked: Boolean,
    val studiedAt: LocalDateTime?,
    val bookmarkedAt: LocalDateTime?
)
