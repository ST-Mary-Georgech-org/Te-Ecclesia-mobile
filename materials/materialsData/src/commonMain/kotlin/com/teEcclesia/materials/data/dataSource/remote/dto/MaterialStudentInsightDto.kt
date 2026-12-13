package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialStudentInsight
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialStudentInsightDto(
    @SerialName("userId")
    val userId: String,
    @SerialName("code")
    val code: String?,
    @SerialName("displayName")
    val displayName: String,
    @SerialName("fullName")
    val fullName: String,
    @SerialName("imageUrl")
    val imageUrl: String?,
    @SerialName("yearId")
    val yearId: Long?,
    @SerialName("yearName")
    val yearName: String?,
    @SerialName("firstOpenedAt")
    val firstOpenedAt: String?,
    @SerialName("lastOpenedAt")
    val lastOpenedAt: String?,
    @SerialName("openCount")
    val openCount: Int,
    @SerialName("downloadCount")
    val downloadCount: Int,
    @SerialName("linkClickCount")
    val linkClickCount: Int,
    @SerialName("studied")
    val studied: Boolean,
    @SerialName("studiedAt")
    val studiedAt: String?,
    @SerialName("bookmarked")
    val bookmarked: Boolean,
    @SerialName("bookmarkedAt")
    val bookmarkedAt: String?
)

fun MaterialStudentInsightDto.toDomain(): MaterialStudentInsight {
    return MaterialStudentInsight(
        userId = userId,
        code = code,
        displayName = displayName,
        fullName = fullName,
        imageUrl = imageUrl,
        yearId = yearId,
        yearName = yearName,
        firstOpenedAt = firstOpenedAt?.toLocalDateTimeOrDefault(),
        lastOpenedAt = lastOpenedAt?.toLocalDateTimeOrDefault(),
        openCount = openCount,
        downloadCount = downloadCount,
        linkClickCount = linkClickCount,
        studied = studied,
        studiedAt = studiedAt?.toLocalDateTimeOrDefault(),
        bookmarked = bookmarked,
        bookmarkedAt = bookmarkedAt?.toLocalDateTimeOrDefault()
    )
}
