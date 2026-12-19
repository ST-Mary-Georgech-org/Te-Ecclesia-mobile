package com.teEcclesia.identity.domain.model

data class KhademProfileRequest(
    val educationalStageId: Long,
    val educationalYearId: Long?,
    val canApproveRequests: Boolean,
    val responsibleStageIds: List<Long>,
    val responsibleYearIds: List<Long>
)
