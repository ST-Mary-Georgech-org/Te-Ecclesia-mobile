package com.teEcclesia.exams.domain.validation

enum class DirectGradeValidationError {
    SCORE_REQUIRED,
    INVALID_SCORE_FORMAT,
    SCORE_OUT_OF_RANGE,
    DUPLICATE_STUDENT_CODE
}
