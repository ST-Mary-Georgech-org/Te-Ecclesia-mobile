package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.MaterialInsightsOverview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialInsightsOverviewDto(
    @SerialName("materialId")
    val materialId: Long,
    @SerialName("materialTitle")
    val materialTitle: String,
    @SerialName("eligibleStudentsCount")
    val eligibleStudentsCount: Long,
    @SerialName("uniqueViewers")
    val uniqueViewers: Long,
    @SerialName("totalOpens")
    val totalOpens: Long,
    @SerialName("uniqueDownloaders")
    val uniqueDownloaders: Long,
    @SerialName("totalDownloads")
    val totalDownloads: Long,
    @SerialName("totalLinkClicks")
    val totalLinkClicks: Long,
    @SerialName("studiedCount")
    val studiedCount: Long,
    @SerialName("studiedPercent")
    val studiedPercent: Double,
    @SerialName("attachments")
    val attachments: List<AttachmentInsightDto>
)

fun MaterialInsightsOverviewDto.toDomain(): MaterialInsightsOverview {
    return MaterialInsightsOverview(
        materialId = materialId,
        materialTitle = materialTitle,
        eligibleStudentsCount = eligibleStudentsCount,
        uniqueViewers = uniqueViewers,
        totalOpens = totalOpens,
        uniqueDownloaders = uniqueDownloaders,
        totalDownloads = totalDownloads,
        totalLinkClicks = totalLinkClicks,
        studiedCount = studiedCount,
        studiedPercent = studiedPercent,
        attachments = attachments.map { it.toDomain() }
    )
}
