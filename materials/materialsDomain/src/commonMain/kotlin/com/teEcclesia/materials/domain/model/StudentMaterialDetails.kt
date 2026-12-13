package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class StudentMaterialDetails(
    val id: Long,
    val title: String,
    val description: String?,
    val levelId: Long,
    val levelName: String,
    val topicId: Long?,
    val topicName: String?,
    val lessonId: Long?,
    val lessonName: String?,
    val linkedExamId: Long?,
    val linkedExamTitle: String?,
    val targetYears: List<MaterialTargetYear>,
    val pinnedByAdmin: Boolean,
    val publishedAt: LocalDateTime?,
    val studied: Boolean,
    val studiedAt: LocalDateTime?,
    val bookmarked: Boolean,
    val bookmarkedAt: LocalDateTime?,
    val openCount: Int,
    val attachments: List<MaterialAttachment>,
    val linkedExam: LinkedExamInfo?
)
