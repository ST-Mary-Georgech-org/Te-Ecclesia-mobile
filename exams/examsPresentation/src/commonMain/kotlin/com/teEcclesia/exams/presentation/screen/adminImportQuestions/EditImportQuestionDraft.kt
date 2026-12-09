package com.teEcclesia.exams.presentation.screen.adminImportQuestions

import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionAcceptedAnswerParam
import com.teEcclesia.exams.domain.model.SaveBankQuestionOptionParam
import com.teEcclesia.exams.domain.validation.ImportQuestionValidationError

data class EditImportQuestionDraft(
    val rowNumber: Int,
    val topicId: Long?,
    val topicName: String,
    val lessonId: Long?,
    val lessonNumberText: String,
    val lessonTitle: String,
    val isNewTopic: Boolean,
    val isNewLesson: Boolean,
    val questionType: QuestionType?,
    val difficulty: QuestionDifficulty?,
    val questionText: String,
    val basePointsText: String,
    val hint: String,
    val isAutoGraded: Boolean,
    val shuffleOptions: Boolean,
    val allowPartialCredit: Boolean,
    val correctBoolean: Boolean?,
    val caseSensitive: Boolean,
    val normalizeArabic: Boolean,
    val normalizeCopticDiacritics: Boolean,
    val allowedFileTypes: String,
    val maxAudioDurationText: String,
    val options: List<SaveBankQuestionOptionParam>,
    val acceptedAnswers: List<SaveBankQuestionAcceptedAnswerParam>,
    val validationErrors: List<ImportQuestionValidationError>
) {
    fun toParsedItem(warnings: List<String> = emptyList()): ParsedImportQuestionItem {
        val parsedPoints = basePointsText.trim().toDoubleOrNull() ?: 0.0
        val parsedLessonNumber = lessonNumberText.trim().toIntOrNull()
        val parsedMaxAudio = maxAudioDurationText.trim().toIntOrNull()
        return ParsedImportQuestionItem(
            rowNumber = rowNumber,
            topicId = topicId,
            topicName = topicName.trim().ifEmpty { null },
            lessonId = lessonId,
            lessonNumber = parsedLessonNumber,
            lessonTitle = lessonTitle.trim().ifEmpty { null },
            isNewTopic = isNewTopic,
            isNewLesson = isNewLesson,
            questionType = questionType,
            difficulty = difficulty,
            questionText = questionText,
            basePoints = parsedPoints,
            hint = hint.trim().ifEmpty { null },
            isAutoGraded = isAutoGraded,
            shuffleOptions = shuffleOptions,
            allowPartialCredit = allowPartialCredit,
            correctBoolean = correctBoolean,
            caseSensitive = caseSensitive,
            normalizeArabic = normalizeArabic,
            normalizeCopticDiacritics = normalizeCopticDiacritics,
            allowedFileTypes = allowedFileTypes.trim().ifEmpty { null },
            maxAudioDurationSeconds = parsedMaxAudio,
            options = options,
            acceptedAnswers = acceptedAnswers,
            valid = validationErrors.isEmpty(),
            errors = emptyList(),
            warnings = warnings
        )
    }

    companion object {
        fun fromParsedItem(
            item: ParsedImportQuestionItem,
            errors: List<ImportQuestionValidationError>
        ): EditImportQuestionDraft {
            return EditImportQuestionDraft(
                rowNumber = item.rowNumber,
                topicId = item.topicId,
                topicName = item.topicName.orEmpty(),
                lessonId = item.lessonId,
                lessonNumberText = item.lessonNumber?.toString().orEmpty(),
                lessonTitle = item.lessonTitle.orEmpty(),
                isNewTopic = item.isNewTopic,
                isNewLesson = item.isNewLesson,
                questionType = item.questionType,
                difficulty = item.difficulty,
                questionText = item.questionText,
                basePointsText = if (item.basePoints > 0.0) item.basePoints.toString() else "",
                hint = item.hint.orEmpty(),
                isAutoGraded = item.isAutoGraded,
                shuffleOptions = item.shuffleOptions,
                allowPartialCredit = item.allowPartialCredit,
                correctBoolean = item.correctBoolean,
                caseSensitive = item.caseSensitive,
                normalizeArabic = item.normalizeArabic,
                normalizeCopticDiacritics = item.normalizeCopticDiacritics,
                allowedFileTypes = item.allowedFileTypes.orEmpty(),
                maxAudioDurationText = item.maxAudioDurationSeconds?.toString().orEmpty(),
                options = item.options,
                acceptedAnswers = item.acceptedAnswers,
                validationErrors = errors
            )
        }
    }
}
