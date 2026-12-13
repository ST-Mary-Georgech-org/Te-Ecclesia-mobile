package com.teEcclesia.materials.domain.model

data class UpdateMaterialParam(
    val title: String,
    val description: String?,
    val topicId: Long?,
    val lessonId: Long?,
    val linkedExamId: Long?,
    val targetYearIds: List<Long>,
    val pinnedByAdmin: Boolean
)
