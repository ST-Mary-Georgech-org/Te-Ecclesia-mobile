package com.teEcclesia.materials.data.dataSource.remote.dto

import com.teEcclesia.materials.domain.model.TopicProgress
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TopicProgressDto(
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("topicName")
    val topicName: String?,
    @SerialName("totalCount")
    val totalCount: Int,
    @SerialName("studiedCount")
    val studiedCount: Int,
    @SerialName("progressPercent")
    val progressPercent: Double
)

fun TopicProgressDto.toDomain(): TopicProgress {
    return TopicProgress(
        topicId = topicId,
        topicName = topicName,
        totalCount = totalCount,
        studiedCount = studiedCount,
        progressPercent = progressPercent
    )
}
