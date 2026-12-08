package com.teEcclesia.exams.presentation.screen.addEditBankQuestion

import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.shared.mapper.extractBlankIndices

private const val DEFAULT_AUDIO_DURATION_SECONDS = 120
private const val MIN_AUDIO_DURATION_SECONDS = 15
private const val MAX_AUDIO_DURATION_SECONDS = 600

data class AddEditBankQuestionUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val questionId: Long? = null,
    val isLoading: Boolean = questionId != null,
    val isError: Boolean = false,
    val isSaving: Boolean = false,
    val topics: List<QuestionTopic> = emptyList(),
    val selectedTopic: QuestionTopic? = null,
    val selectedLesson: QuestionTopicLesson? = null,
    val questionType: QuestionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
    val difficulty: QuestionDifficulty = QuestionDifficulty.MEDIUM,
    val questionText: String = "",
    val basePointsText: String = "1",
    val showHintField: Boolean = false,
    val hint: String = "",
    val imagePath: String? = null,
    val imageUrl: String? = null,
    val isUploadingImage: Boolean = false,
    val zoomImageUrl: String? = null,
    val isAutoGraded: Boolean = true,
    val shuffleOptions: Boolean = true,
    val allowPartialCredit: Boolean = false,
    val correctBoolean: Boolean? = true,
    val caseSensitive: Boolean = false,
    val normalizeArabic: Boolean = true,
    val normalizeCopticDiacritics: Boolean = true,
    val allowedFileType: AllowedFileTypeOption = AllowedFileTypeOption.ANY,
    val maxAudioDurationSeconds: Int = DEFAULT_AUDIO_DURATION_SECONDS,
    val options: List<BankOptionDraft> = defaultInitialOptions(),
    val acceptedAnswers: List<BankAcceptedAnswerDraft> = defaultInitialAcceptedAnswers(),
    val isTypePickerVisible: Boolean = false,
    val isTopicPickerVisible: Boolean = false,
    val isLessonPickerVisible: Boolean = false,
    val isCopticKeyboardEnabled: Boolean = false,
    val activeCopticTarget: BankQuestionCopticTarget? = null
)

fun defaultInitialOptions(): List<BankOptionDraft> {
    return listOf(
        BankOptionDraft(localId = 1, text = "", matchText = "", isCorrect = true),
        BankOptionDraft(localId = 2, text = "", matchText = "", isCorrect = false)
    )
}

fun defaultInitialAcceptedAnswers(): List<BankAcceptedAnswerDraft> {
    return listOf(
        BankAcceptedAnswerDraft(localId = 10, blankIndex = 1, text = "")
    )
}

fun AddEditBankQuestionUiState.detectedBlankIndices(): List<Int> {
    return extractBlankIndices(questionText)
}

fun AddEditBankQuestionUiState.parsedBasePoints(): Double? {
    return basePointsText.toDoubleOrNull()?.takeIf { it > 0.0 }
}

fun AddEditBankQuestionUiState.isSaveEnabled(): Boolean {
    if (isLoading || isSaving || isUploadingImage) return false
    if (questionText.isBlank() || parsedBasePoints() == null) return false
    return when (questionType) {
        QuestionType.MULTIPLE_CHOICE_SINGLE -> {
            options.size >= 2 &&
                options.all { it.text.isNotBlank() } &&
                options.count { it.isCorrect } == 1
        }

        QuestionType.MULTIPLE_CHOICE_MULTI -> {
            options.size >= 2 &&
                options.all { it.text.isNotBlank() } &&
                options.count { it.isCorrect } >= 1
        }

        QuestionType.TRUE_FALSE -> correctBoolean != null
        QuestionType.MATCHING -> {
            options.size >= 2 &&
                options.all { it.text.isNotBlank() && it.matchText.isNotBlank() }
        }

        QuestionType.ORDERING -> options.size >= 2 && options.all { it.text.isNotBlank() }
        QuestionType.SHORT_ANSWER -> !isAutoGraded || acceptedAnswers.any { it.text.isNotBlank() }
        QuestionType.FILL_IN_THE_BLANK -> {
            val blanks = detectedBlankIndices()
            blanks.isNotEmpty() && (
                !isAutoGraded || blanks.all { blankIndex ->
                    acceptedAnswers.any { it.blankIndex == blankIndex && it.text.isNotBlank() }
                }
                )
        }

        QuestionType.ESSAY, QuestionType.FILE_UPLOAD -> true
        QuestionType.AUDIO_RECORDING -> {
            maxAudioDurationSeconds in MIN_AUDIO_DURATION_SECONDS..MAX_AUDIO_DURATION_SECONDS
        }
    }
}
