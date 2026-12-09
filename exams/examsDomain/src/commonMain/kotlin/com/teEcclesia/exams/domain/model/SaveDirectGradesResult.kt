package com.teEcclesia.exams.domain.model

data class SaveDirectGradesResult(
    val examId: Long,
    val savedCount: Int,
    val gradedCount: Int,
    val absentCount: Int
)
