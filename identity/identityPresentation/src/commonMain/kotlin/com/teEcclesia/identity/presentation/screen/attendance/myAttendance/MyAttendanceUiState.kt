package com.teEcclesia.identity.presentation.screen.attendance.myAttendance

import com.teEcclesia.identity.domain.model.attendance.UserAttendanceHistory

data class MyAttendanceUiState(
    val members: List<MyAttendanceMemberUi> = emptyList(),
    val selectedMember: MyAttendanceMemberUi? = null,
    val isLoadingMembers: Boolean = false,
    val history: List<UserAttendanceHistory> = emptyList(),
    val totalItems: Long = 0,
    val isLoading: Boolean = true,
    val isPagingLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLastPage: Boolean = false
)

val MyAttendanceUiState.hasMultipleMembers: Boolean
    get() = members.size > 1
