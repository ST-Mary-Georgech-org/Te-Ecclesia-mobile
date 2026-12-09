package com.teEcclesia.exams.domain.model

enum class GradingActionType {
    AUTO_GRADED,
    MANUAL_GRADE,
    MAX_SCORE_RESCALED,
    ARCHIVED,
    UNARCHIVED,
    DIRECT_GRADE_RECORDED,
    DIRECT_GRADE_UPDATED,
    MARKED_ABSENT;

    companion object {
        fun fromStringOrDefault(value: String?): GradingActionType {
            return entries.firstOrNull { it.name == value } ?: MANUAL_GRADE
        }
    }
}
