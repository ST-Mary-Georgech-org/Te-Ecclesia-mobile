package com.teEcclesia.identity.presentation.screen.adminControl

data class AdminControlUiState(
    val currentAcademicYear: String = "",
    val deletionRequestsCount: Long = 0,
    val unreadNotificationsCount: Long = 0,
    val isRefreshing: Boolean = false,
    val canAddUser: Boolean = false,
    val canSearchUsers: Boolean = false
)
