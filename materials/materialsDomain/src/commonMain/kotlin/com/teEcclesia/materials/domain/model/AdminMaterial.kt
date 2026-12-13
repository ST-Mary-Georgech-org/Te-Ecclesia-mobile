package com.teEcclesia.materials.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminMaterial(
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
    val status: MaterialStatus,
    val pinnedByAdmin: Boolean,
    val scheduledPublishAt: LocalDateTime?,
    val publishedAt: LocalDateTime?,
    val archivedAt: LocalDateTime?,
    val notifyOnPublish: Boolean,
    val notificationSentAt: LocalDateTime?,
    val attachments: List<MaterialAttachment>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
