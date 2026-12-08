package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class AdminExamDetail(
    val id: Long,
    val title: String,
    val description: String?,
    val levelId: Long,
    val defaultTopicId: Long?,
    val defaultTopicName: String?,
    val totalScore: Double,
    val shuffleQuestions: Boolean,
    val targetYearIds: List<Long>,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val status: AdminExamStatus,
    val blueprintRules: List<AdminBlueprintRule>,
    val pinnedQuestions: List<AdminPinnedQuestion>,
    val blockedUsers: List<AdminBlockedUser>,
    val minAttendancePercentage: Int?,
    val attendanceEvents: List<AdminExamAttendanceEvent>
)
