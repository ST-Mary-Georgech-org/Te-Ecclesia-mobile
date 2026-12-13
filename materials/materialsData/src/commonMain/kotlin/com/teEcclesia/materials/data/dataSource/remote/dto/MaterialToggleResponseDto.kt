package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialToggleResult
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialToggleResponseDto(
    @SerialName("materialId")
    val materialId: Long,
    @SerialName("studied")
    val studied: Boolean,
    @SerialName("bookmarked")
    val bookmarked: Boolean,
    @SerialName("studiedAt")
    val studiedAt: String?,
    @SerialName("bookmarkedAt")
    val bookmarkedAt: String?
)

fun MaterialToggleResponseDto.toDomain(): MaterialToggleResult {
    return MaterialToggleResult(
        materialId = materialId,
        studied = studied,
        bookmarked = bookmarked,
        studiedAt = studiedAt?.toLocalDateTimeOrDefault(),
        bookmarkedAt = bookmarkedAt?.toLocalDateTimeOrDefault()
    )
}
