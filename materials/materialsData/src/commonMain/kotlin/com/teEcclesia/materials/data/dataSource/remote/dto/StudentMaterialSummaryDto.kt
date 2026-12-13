package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.StudentMaterialSummary
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentMaterialSummaryDto(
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
    @SerialName("pinnedByAdmin")
    val pinnedByAdmin: Boolean,
    @SerialName("publishedAt")
    val publishedAt: String?,
    @SerialName("studied")
    val studied: Boolean,
    @SerialName("bookmarked")
    val bookmarked: Boolean,
    @SerialName("openCount")
    val openCount: Int,
    @SerialName("attachments")
    val attachments: List<MaterialAttachmentDto>
)

fun StudentMaterialSummaryDto.toDomain(
    cachedPaths: Map<Long, String> = emptyMap()
): StudentMaterialSummary {
    return StudentMaterialSummary(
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
        pinnedByAdmin = pinnedByAdmin,
        publishedAt = publishedAt?.toLocalDateTimeOrDefault(),
        studied = studied,
        bookmarked = bookmarked,
        openCount = openCount,
        attachments = attachments.map { it.toDomain(cachedPaths[it.id]) }
    )
}
