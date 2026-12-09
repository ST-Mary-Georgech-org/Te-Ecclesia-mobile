package com.teEcclesia.exams.domain.validation

enum class ExamFormValidationError {
    TITLE_REQUIRED,
    TARGET_YEARS_REQUIRED,
    TOTAL_SCORE_MUST_BE_POSITIVE,
    INVALID_PASSING_SCORE_FORMAT,
    PASSING_SCORE_OUT_OF_RANGE
}
