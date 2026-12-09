package com.teEcclesia.identity.data.dataSource.remote.dto.auth.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.teEcclesia.identity.domain.model.KhademProfileRequest

@Serializable
data class KhademProfileRequestDto(
    @SerialName("educationalStageId")
    val educationalStageId: Long,
    @SerialName("educationalYearId")
    val educationalYearId: Long? = null,
    @SerialName("canApproveRequests")
    val canApproveRequests: Boolean = false,
    @SerialName("responsibleStageIds")
    val responsibleStageIds: List<Long> = emptyList(),
    @SerialName("responsibleYearIds")
    val responsibleYearIds: List<Long> = emptyList(),
    @SerialName("canManageExams")
    val canManageExams: Boolean? = null,
    @SerialName("canManageAllExamLevels")
    val canManageAllExamLevels: Boolean? = null,
    @SerialName("responsibleDeaconsSchoolLevelIds")
    val responsibleDeaconsSchoolLevelIds: List<Long>? = null
)

fun KhademProfileRequest.toDto() = KhademProfileRequestDto(
    educationalStageId = educationalStageId,
    educationalYearId = educationalYearId,
    canApproveRequests = canApproveRequests,
    responsibleStageIds = responsibleStageIds,
    responsibleYearIds = responsibleYearIds,
    canManageExams = canManageExams,
    canManageAllExamLevels = canManageAllExamLevels,
    responsibleDeaconsSchoolLevelIds = responsibleDeaconsSchoolLevelIds
)
