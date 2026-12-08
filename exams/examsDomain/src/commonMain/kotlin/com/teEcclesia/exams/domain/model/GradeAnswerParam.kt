package com.teEcclesia.exams.domain.model

data class GradeAnswerParam(
    val answerId: Long,
    val earnedPoints: Double,
    val feedback: String?
)
