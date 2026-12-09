package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ScoreDistributionBucket
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScoreBucketDto(
    @SerialName("label")
    val label: String,
    @SerialName("minPercentage")
    val minPercentage: Int,
    @SerialName("maxPercentage")
    val maxPercentage: Int,
    @SerialName("count")
    val count: Int,
    @SerialName("percentage")
    val percentage: Double
)

fun ScoreBucketDto.toDomain() = ScoreDistributionBucket(
    label = label,
    minPercentage = minPercentage,
    maxPercentage = maxPercentage,
    count = count,
    percentage = percentage
)
