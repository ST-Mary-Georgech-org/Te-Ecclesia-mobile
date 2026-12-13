package com.teEcclesia.identity.domain.model

data class NavigationPermissions(
    val isAdmin: Boolean,
    val hasRequestsAccess: Boolean,
    val hasAttendanceAccess: Boolean,
    val canManageExams: Boolean,
    val canManageMaterials: Boolean,
    val hasReadableMaterialsAccess: Boolean,
    val hasStudentExamsAccess: Boolean,
    val hasExamsAccess: Boolean,
    val hasDeaconsStudyAccess: Boolean
)
