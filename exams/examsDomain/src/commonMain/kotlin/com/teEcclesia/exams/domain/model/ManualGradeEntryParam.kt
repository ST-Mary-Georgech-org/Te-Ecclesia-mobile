package com.teEcclesia.exams.domain.model

data class ManualGradeEntryParam(
    val answerId: Long,
    val earnedPoints: Double,
    val feedback: String?
)
