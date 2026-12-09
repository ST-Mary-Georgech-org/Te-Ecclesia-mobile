package com.teEcclesia.exams.domain.model

data class PublishExamResultsParam(
    val visibilityMode: ResultVisibilityMode,
    val showCorrectAnswers: Boolean,
    val notifyStudents: Boolean
)
