package com.teEcclesia.identity.presentation.screen.attendance.myAttendance

interface MyAttendanceInteractionListener {
    fun onSelectMember(member: MyAttendanceMemberUi)
    fun onRefresh()
    fun onLoadMore()
}
