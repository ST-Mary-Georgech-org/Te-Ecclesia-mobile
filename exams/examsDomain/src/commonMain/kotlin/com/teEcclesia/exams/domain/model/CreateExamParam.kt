package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class CreateExamParam(
    val levelId: Long,
    val defaultTopicId: Long?,
    val targetYearIds: List<Long>,
    val title: String,
    val description: String?,
    val totalScore: Double,
    val shuffleQuestions: Boolean,
    val showQuestionPoints: Boolean,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val blueprintRules: List<CreateBlueprintRuleParam>,
    val pinnedQuestions: List<CreatePinnedQuestionParam>,
    val blockedUserIds: List<String>,
    val minAttendancePercentage: Int?,
    val attendanceEventIds: List<Long>,
    val examType: ExamType,
    val passingScore: Double?,
    val durationMinutes: Int?,
    val resourceUrl: String?,
    val resourceLabel: String?
)
