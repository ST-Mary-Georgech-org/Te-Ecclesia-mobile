package com.teEcclesia.identity.domain.model

import com.teEcclesia.lookups.domain.model.LookupResponse

data class KhademProfileResponse(
    val educationalStage: LookupResponse,
    val educationalYear: LookupResponse?,
    val canApproveRequests: Boolean = false,
    val responsibleStages: List<LookupResponse> = emptyList(),
    val responsibleYears: List<LookupResponse> = emptyList(),
    val canManageExams: Boolean = false,
    val canManageMaterials: Boolean = false,
    val canManageAllExamLevels: Boolean = false,
    val responsibleDeaconsSchoolLevels: List<LookupResponse> = emptyList()
)
