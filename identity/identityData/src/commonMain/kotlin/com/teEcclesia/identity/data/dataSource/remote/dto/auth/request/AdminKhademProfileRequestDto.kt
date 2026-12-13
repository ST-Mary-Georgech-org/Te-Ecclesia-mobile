package com.teEcclesia.identity.data.dataSource.remote.dto.auth.request

import com.teEcclesia.identity.domain.model.AdminKhademProfileRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminKhademProfileRequestDto(
    @SerialName("canManageExams")
    val canManageExams: Boolean,
    @SerialName("canManageMaterials")
    val canManageMaterials: Boolean,
    @SerialName("canManageAllExamLevels")
    val canManageAllExamLevels: Boolean,
    @SerialName("responsibleDeaconsSchoolLevelIds")
    val responsibleDeaconsSchoolLevelIds: List<Long>
)

fun AdminKhademProfileRequest.toDto() = AdminKhademProfileRequestDto(
    canManageExams = canManageExams,
    canManageMaterials = canManageMaterials,
    canManageAllExamLevels = canManageAllExamLevels,
    responsibleDeaconsSchoolLevelIds = responsibleDeaconsSchoolLevelIds
)
