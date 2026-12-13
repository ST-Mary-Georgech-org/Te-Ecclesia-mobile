package com.teEcclesia.materials.domain.model

data class CreateMaterialParam(
    val title: String,
    val description: String?,
    val levelId: Long,
    val topicId: Long?,
    val lessonId: Long?,
    val linkedExamId: Long?,
    val targetYearIds: List<Long>,
    val pinnedByAdmin: Boolean
)
