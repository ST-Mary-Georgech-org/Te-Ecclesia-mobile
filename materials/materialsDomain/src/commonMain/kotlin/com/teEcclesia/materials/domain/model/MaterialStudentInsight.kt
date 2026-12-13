package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class MaterialStudentInsight(
    val userId: String,
    val code: String?,
    val displayName: String,
    val fullName: String,
    val imageUrl: String?,
    val yearId: Long?,
    val yearName: String?,
    val firstOpenedAt: LocalDateTime?,
    val lastOpenedAt: LocalDateTime?,
    val openCount: Int,
    val downloadCount: Int,
    val linkClickCount: Int,
    val studied: Boolean,
    val studiedAt: LocalDateTime?,
    val bookmarked: Boolean,
    val bookmarkedAt: LocalDateTime?
)
