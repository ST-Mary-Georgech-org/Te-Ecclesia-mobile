package com.teEcclesia.materials.domain.model

import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.StudentExamStatus
import kotlinx.datetime.LocalDateTime

data class LinkedExamInfo(
    val id: Long,
    val title: String,
    val examType: ExamType,
    val status: StudentExamStatus?,
    val hasInProgressAttempt: Boolean,
    val canViewDetailedReview: Boolean,
    val startAt: LocalDateTime?,
    val endAt: LocalDateTime?,
    val totalScore: Double?,
    val studentScore: Double?
)
