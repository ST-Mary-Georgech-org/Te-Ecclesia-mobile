package com.teEcclesia.exams.domain.model

data class ScoreDistributionBucket(
    val label: String,
    val minPercentage: Int,
    val maxPercentage: Int,
    val count: Int,
    val percentage: Double
)
