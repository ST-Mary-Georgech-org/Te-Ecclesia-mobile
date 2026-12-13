package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.MaterialStatus
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminMaterialDto(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("levelName")
    val levelName: String,
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("topicName")
    val topicName: String?,
    @SerialName("lessonId")
    val lessonId: Long?,
    @SerialName("lessonName")
    val lessonName: String?,
    @SerialName("linkedExamId")
    val linkedExamId: Long?,
    @SerialName("linkedExamTitle")
    val linkedExamTitle: String?,
    @SerialName("targetYears")
    val targetYears: List<MaterialTargetYearDto>,
    @SerialName("status")
    val status: MaterialStatus,
    @SerialName("pinnedByAdmin")
    val pinnedByAdmin: Boolean,
    @SerialName("scheduledPublishAt")
    val scheduledPublishAt: String?,
    @SerialName("publishedAt")
    val publishedAt: String?,
    @SerialName("archivedAt")
    val archivedAt: String?,
    @SerialName("notifyOnPublish")
    val notifyOnPublish: Boolean,
    @SerialName("notificationSentAt")
    val notificationSentAt: String?,
    @SerialName("attachments")
    val attachments: List<MaterialAttachmentDto>,
    @SerialName("createdAt")
    val createdAt: String,
    @SerialName("updatedAt")
    val updatedAt: String
)

fun AdminMaterialDto.toDomain(
    cachedPaths: Map<Long, String> = emptyMap()
): AdminMaterial {
    return AdminMaterial(
        id = id,
        title = title,
        description = description,
        levelId = levelId,
        levelName = levelName,
        topicId = topicId,
        topicName = topicName,
        lessonId = lessonId,
        lessonName = lessonName,
        linkedExamId = linkedExamId,
        linkedExamTitle = linkedExamTitle,
        targetYears = targetYears.map { it.toDomain() },
        status = status,
        pinnedByAdmin = pinnedByAdmin,
        scheduledPublishAt = scheduledPublishAt?.toLocalDateTimeOrDefault(),
        publishedAt = publishedAt?.toLocalDateTimeOrDefault(),
        archivedAt = archivedAt?.toLocalDateTimeOrDefault(),
        notifyOnPublish = notifyOnPublish,
        notificationSentAt = notificationSentAt?.toLocalDateTimeOrDefault(),
        attachments = attachments.map { it.toDomain(cachedPaths[it.id]) },
        createdAt = createdAt.toLocalDateTimeOrDefault(),
        updatedAt = updatedAt.toLocalDateTimeOrDefault()
    )
}
