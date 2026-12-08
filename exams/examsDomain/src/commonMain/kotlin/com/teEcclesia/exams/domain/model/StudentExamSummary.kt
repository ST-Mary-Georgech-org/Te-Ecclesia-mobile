package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class StudentExamSummary(
    val id: Long,
    val title: String,
    val description: String?,
    val totalScore: Double,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val status: StudentExamStatus,
    val questionCount: Int,
    val blockInfo: StudentExamBlockInfo?
)
