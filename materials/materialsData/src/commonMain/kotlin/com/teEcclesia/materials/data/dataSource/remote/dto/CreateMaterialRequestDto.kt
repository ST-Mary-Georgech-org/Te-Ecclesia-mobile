package com.teEcclesia.materials.data.dataSource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateMaterialRequestDto(
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String?,
    @SerialName("levelId")
    val levelId: Long,
    @SerialName("topicId")
    val topicId: Long?,
    @SerialName("lessonId")
    val lessonId: Long?,
    @SerialName("linkedExamId")
    val linkedExamId: Long?,
    @SerialName("targetYearIds")
    val targetYearIds: List<Long>,
    @SerialName("pinnedByAdmin")
    val pinnedByAdmin: Boolean
)
