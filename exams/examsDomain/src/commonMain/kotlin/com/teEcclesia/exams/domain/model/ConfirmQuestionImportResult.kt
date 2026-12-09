package com.teEcclesia.exams.domain.model

data class ConfirmQuestionImportResult(
    val importedCount: Int,
    val createdTopicsCount: Int,
    val createdLessonsCount: Int,
    val questionIds: List<Long>
)
