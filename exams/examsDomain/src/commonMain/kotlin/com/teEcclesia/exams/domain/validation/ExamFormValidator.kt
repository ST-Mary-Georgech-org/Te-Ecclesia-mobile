package com.teEcclesia.exams.domain.validation

object ExamFormValidator {
    private val DECIMAL_REGEX = Regex("^\\d+(\\.\\d{1,2})?$")

    fun validateTitle(title: String): ExamFormValidationError? {
        return if (title.isBlank()) ExamFormValidationError.TITLE_REQUIRED else null
    }

    fun validateTargetYears(targetYearIds: List<Long>): ExamFormValidationError? {
        return if (targetYearIds.isEmpty()) ExamFormValidationError.TARGET_YEARS_REQUIRED else null
    }

    fun validatePassingScore(
        passingScoreInput: String,
        totalScore: Double
    ): ExamFormValidationError? {
        val trimmed = passingScoreInput.trim()
        if (trimmed.isEmpty()) return null
        if (!DECIMAL_REGEX.matches(trimmed)) return ExamFormValidationError.INVALID_PASSING_SCORE_FORMAT
        val parsed = trimmed.toDoubleOrNull() ?: return ExamFormValidationError.INVALID_PASSING_SCORE_FORMAT
        if (parsed < 0.0 || parsed > totalScore) return ExamFormValidationError.PASSING_SCORE_OUT_OF_RANGE
        return null
    }
}
