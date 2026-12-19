package com.teEcclesia.identity.data.dataSource.remote.dto.auth.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.teEcclesia.identity.domain.model.KhademProfileRequest

@Serializable
data class KhademProfileRequestDto(
    @SerialName("educationalStageId")
    val educationalStageId: Long,
    @SerialName("educationalYearId")
    val educationalYearId: Long?,
    @SerialName("canApproveRequests")
    val canApproveRequests: Boolean,
    @SerialName("responsibleStageIds")
    val responsibleStageIds: List<Long>,
    @SerialName("responsibleYearIds")
    val responsibleYearIds: List<Long>
)

fun KhademProfileRequest.toDto() = KhademProfileRequestDto(
    educationalStageId = educationalStageId,
    educationalYearId = educationalYearId,
    canApproveRequests = canApproveRequests,
    responsibleStageIds = responsibleStageIds,
    responsibleYearIds = responsibleYearIds
)
