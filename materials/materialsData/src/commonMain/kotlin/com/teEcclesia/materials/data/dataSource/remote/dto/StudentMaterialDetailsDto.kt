package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.StudentMaterialDetails
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentMaterialDetailsDto(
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
    @SerialName("pinnedByAdmin")
    val pinnedByAdmin: Boolean,
    @SerialName("publishedAt")
    val publishedAt: String?,
    @SerialName("studied")
    val studied: Boolean,
    @SerialName("studiedAt")
    val studiedAt: String?,
    @SerialName("bookmarked")
    val bookmarked: Boolean,
    @SerialName("bookmarkedAt")
    val bookmarkedAt: String?,
    @SerialName("openCount")
    val openCount: Int,
    @SerialName("attachments")
    val attachments: List<MaterialAttachmentDto>,
    @SerialName("linkedExam")
    val linkedExam: LinkedExamInfoDto?
)

fun StudentMaterialDetailsDto.toDomain(
    cachedPaths: Map<Long, String> = emptyMap()
): StudentMaterialDetails {
    return StudentMaterialDetails(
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
        pinnedByAdmin = pinnedByAdmin,
        publishedAt = publishedAt?.toLocalDateTimeOrDefault(),
        studied = studied,
        studiedAt = studiedAt?.toLocalDateTimeOrDefault(),
        bookmarked = bookmarked,
        bookmarkedAt = bookmarkedAt?.toLocalDateTimeOrDefault(),
        openCount = openCount,
        attachments = attachments.map { it.toDomain(cachedPaths[it.id]) },
        linkedExam = linkedExam?.toDomain()
    )
}
