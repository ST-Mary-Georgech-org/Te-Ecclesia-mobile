package com.teEcclesia.identity.domain.model

data class AdminKhademProfileRequest(
    val canManageExams: Boolean,
    val canManageMaterials: Boolean,
    val canManageAllExamLevels: Boolean,
    val responsibleDeaconsSchoolLevelIds: List<Long>
)
