package com.teEcclesia.exams.domain.model

data class AdminBlockedUser(
    val id: String,
    val name: String,
    val code: String?,
    val imageUrl: String?,
    val deaconsSchoolLevelName: String?,
    val deaconsSchoolYearName: String?
)
