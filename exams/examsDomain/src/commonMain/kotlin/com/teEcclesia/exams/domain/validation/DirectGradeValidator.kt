package com.teEcclesia.exams.domain.validation

import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem

object DirectGradeValidator {
    private val SCORE_REGEX = Regex("^\\d+(\\.\\d{1,2})?$")

    fun validateScoreInput(
        scoreInput: String,
        absent: Boolean,
        maxScore: Double
    ): DirectGradeValidationError? {
        if (absent) return null
        val trimmed = scoreInput.trim()
        if (trimmed.isEmpty()) return DirectGradeValidationError.SCORE_REQUIRED
        if (!SCORE_REGEX.matches(trimmed)) return DirectGradeValidationError.INVALID_SCORE_FORMAT
        val parsed = trimmed.toDoubleOrNull() ?: return DirectGradeValidationError.INVALID_SCORE_FORMAT
        if (parsed < 0.0 || parsed > maxScore) return DirectGradeValidationError.SCORE_OUT_OF_RANGE
        return null
    }

    fun findDuplicateStudentCodes(items: List<ParsedDirectGradeImportItem>): Set<String> {
        val seen = mutableSetOf<String>()
        val duplicates = mutableSetOf<String>()
        for (item in items) {
            val normalized = item.studentCode.trim().uppercase()
            if (normalized.isNotEmpty() && !seen.add(normalized)) {
                duplicates.add(normalized)
            }
        }
        return duplicates
    }
}
