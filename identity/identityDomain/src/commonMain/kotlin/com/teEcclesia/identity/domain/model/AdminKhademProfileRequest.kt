package com.teEcclesia.identity.domain.model

data class AdminKhademProfileRequest(
    val canManageExams: Boolean,
    val canManageAllExamLevels: Boolean,
    val responsibleDeaconsSchoolLevelIds: List<Long>
)
