package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.UpdateExamManagerPermissionsParam
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateExamManagerPermissionsRequestDto(
    @SerialName("canManageExams")
    val canManageExams: Boolean,
    @SerialName("canManageMaterials")
    val canManageMaterials: Boolean,
    @SerialName("canManageAllExamLevels")
    val canManageAllExamLevels: Boolean,
    @SerialName("responsibleDeaconsSchoolLevelIds")
    val responsibleDeaconsSchoolLevelIds: List<Long>
)

fun UpdateExamManagerPermissionsParam.toDto() = UpdateExamManagerPermissionsRequestDto(
    canManageExams = canManageExams,
    canManageMaterials = canManageMaterials,
    canManageAllExamLevels = canManageAllExamLevels,
    responsibleDeaconsSchoolLevelIds = responsibleDeaconsSchoolLevelIds
)
