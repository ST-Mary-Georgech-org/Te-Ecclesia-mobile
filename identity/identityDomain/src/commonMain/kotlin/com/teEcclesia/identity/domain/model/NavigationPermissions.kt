package com.teEcclesia.identity.domain.model

data class NavigationPermissions(
    val isAdmin: Boolean,
    val hasRequestsAccess: Boolean,
    val hasAttendanceAccess: Boolean,
    val hasExamsAccess: Boolean
)
