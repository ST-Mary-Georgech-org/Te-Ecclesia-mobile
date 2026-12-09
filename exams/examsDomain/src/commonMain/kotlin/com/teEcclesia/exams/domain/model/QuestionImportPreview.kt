package com.teEcclesia.exams.domain.model

data class QuestionImportPreview(
    val totalRows: Int,
    val validCount: Int,
    val invalidCount: Int,
    val newTopicsToCreate: List<String>,
    val newLessonsToCreate: List<NewLessonPreview>,
    val items: List<ParsedImportQuestionItem>
)
