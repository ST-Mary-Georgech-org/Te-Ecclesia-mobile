package com.teEcclesia.exams.domain.validation

object ExamFormValidator {
    private val DECIMAL_REGEX = Regex("^\\d+(\\.\\d{1,2})?$")
    private val DIGITS_ONLY_REGEX = Regex("^\\d+$")
    private val RESOURCE_URL_REGEX = Regex("^https?://[^\\s/]+(\\S*)?$", RegexOption.IGNORE_CASE)
    private const val MIN_DURATION_MINUTES = 1
    private const val MAX_DURATION_MINUTES = 1440
    private const val MAX_RESOURCE_URL_LENGTH = 2048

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

    fun validateDurationMinutes(durationInput: String): ExamFormValidationError? {
        val trimmed = durationInput.trim()
        if (trimmed.isEmpty()) return null
        if (!DIGITS_ONLY_REGEX.matches(trimmed)) return ExamFormValidationError.INVALID_DURATION_MINUTES
        val parsed = trimmed.toIntOrNull() ?: return ExamFormValidationError.INVALID_DURATION_MINUTES
        if (parsed !in MIN_DURATION_MINUTES..MAX_DURATION_MINUTES) {
            return ExamFormValidationError.INVALID_DURATION_MINUTES
        }
        return null
    }

    fun validateResourceUrl(urlInput: String): ExamFormValidationError? {
        val trimmed = urlInput.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.length > MAX_RESOURCE_URL_LENGTH || !RESOURCE_URL_REGEX.matches(trimmed)) {
            return ExamFormValidationError.INVALID_RESOURCE_URL
        }
        return null
    }
}
