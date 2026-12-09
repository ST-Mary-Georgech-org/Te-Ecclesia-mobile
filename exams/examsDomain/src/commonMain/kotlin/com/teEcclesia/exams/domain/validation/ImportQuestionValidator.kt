package com.teEcclesia.exams.domain.validation

import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionType

object ImportQuestionValidator {
    private const val BLANK_PLACEHOLDER = "___"

    fun validate(item: ParsedImportQuestionItem): List<ImportQuestionValidationError> {
        val errors = mutableListOf<ImportQuestionValidationError>()
        val questionType = item.questionType
        if (questionType == null) {
            errors.add(ImportQuestionValidationError.QUESTION_TYPE_REQUIRED)
        }
        if (item.difficulty == null) {
            errors.add(ImportQuestionValidationError.DIFFICULTY_REQUIRED)
        }
        if (item.questionText.isBlank()) {
            errors.add(ImportQuestionValidationError.QUESTION_TEXT_REQUIRED)
        }
        if (item.basePoints <= 0.0) {
            errors.add(ImportQuestionValidationError.BASE_POINTS_MUST_BE_POSITIVE)
        }
        if (questionType != null) {
            validateByType(questionType = questionType, item = item, errors = errors)
        }
        return errors
    }

    private fun validateByType(
        questionType: QuestionType,
        item: ParsedImportQuestionItem,
        errors: MutableList<ImportQuestionValidationError>
    ) {
        when (questionType) {
            QuestionType.MULTIPLE_CHOICE_SINGLE -> {
                if (item.options.size < 2) {
                    errors.add(ImportQuestionValidationError.MCQ_MIN_OPTIONS)
                }
                if (item.options.count { it.isCorrect } != 1) {
                    errors.add(ImportQuestionValidationError.MCQ_SINGLE_EXACTLY_ONE_CORRECT)
                }
            }
            QuestionType.MULTIPLE_CHOICE_MULTI -> {
                if (item.options.size < 2) {
                    errors.add(ImportQuestionValidationError.MCQ_MIN_OPTIONS)
                }
                if (item.options.none { it.isCorrect }) {
                    errors.add(ImportQuestionValidationError.MCQ_MULTI_MIN_ONE_CORRECT)
                }
            }
            QuestionType.TRUE_FALSE -> {
                if (item.correctBoolean == null) {
                    errors.add(ImportQuestionValidationError.TRUE_FALSE_NEEDS_CORRECT_BOOLEAN)
                }
            }
            QuestionType.MATCHING -> {
                if (item.options.size < 2) {
                    errors.add(ImportQuestionValidationError.MATCHING_MIN_PAIRS)
                }
                if (item.options.any { it.optionText.isBlank() || it.matchText.isNullOrBlank() }) {
                    errors.add(ImportQuestionValidationError.MATCHING_INCOMPLETE_PAIR)
                }
            }
            QuestionType.ORDERING -> {
                if (item.options.size < 2) {
                    errors.add(ImportQuestionValidationError.ORDERING_MIN_ITEMS)
                }
            }
            QuestionType.FILL_IN_THE_BLANK -> {
                val blankCount = countBlanks(item.questionText)
                if (blankCount == 0) {
                    errors.add(ImportQuestionValidationError.FILL_IN_BLANK_MISSING_PLACEHOLDER)
                } else {
                    val coveredBlanks = item.acceptedAnswers
                        .filter { it.acceptedText.isNotBlank() }
                        .map { it.blankIndex }
                        .toSet()
                    val allCovered = (1..blankCount).all { it in coveredBlanks }
                    if (!allCovered) {
                        errors.add(ImportQuestionValidationError.FILL_IN_BLANK_MISMATCH)
                    }
                }
            }
            QuestionType.SHORT_ANSWER -> {
                if (item.isAutoGraded && item.acceptedAnswers.none { it.acceptedText.isNotBlank() }) {
                    errors.add(ImportQuestionValidationError.SHORT_ANSWER_NEEDS_ACCEPTED)
                }
            }
            QuestionType.AUDIO_RECORDING -> {
                val maxSeconds = item.maxAudioDurationSeconds
                if (maxSeconds != null && maxSeconds <= 0) {
                    errors.add(ImportQuestionValidationError.AUDIO_DURATION_MUST_BE_POSITIVE)
                }
            }
            QuestionType.ESSAY,
            QuestionType.FILE_UPLOAD -> Unit
        }
    }

    private fun countBlanks(text: String): Int {
        var count = 0
        var index = 0
        while (true) {
            val found = text.indexOf(BLANK_PLACEHOLDER, index)
            if (found < 0) break
            count++
            index = found + BLANK_PLACEHOLDER.length
        }
        return count
    }
}
