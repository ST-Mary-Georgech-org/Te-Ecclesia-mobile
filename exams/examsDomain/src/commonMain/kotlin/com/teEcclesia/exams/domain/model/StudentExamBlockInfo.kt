package com.teEcclesia.exams.domain.model

data class StudentExamBlockInfo(
    val reason: ExamBlockReason,
    val requiredAttendancePercentage: Int?,
    val actualAttendancePercentage: Int?,
    val attendedEventsCount: Int?,
    val requiredEventsCount: Int?
)
