package com.teEcclesia.exams.domain.model

data class UpdateExamManagerPermissionsParam(
    val canManageExams: Boolean,
    val canManageMaterials: Boolean,
    val canManageAllExamLevels: Boolean,
    val responsibleDeaconsSchoolLevelIds: List<Long>
)
