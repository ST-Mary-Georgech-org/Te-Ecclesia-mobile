package com.teEcclesia.materials.domain.model

data class TopicProgress(
    val topicId: Long?,
    val topicName: String?,
    val totalCount: Int,
    val studiedCount: Int,
    val progressPercent: Double
)
