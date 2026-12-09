package com.teEcclesia.exams.domain.model

data class ConfirmImportQuestionItemParam(
    val topicId: Long?,
    val topicName: String?,
    val lessonId: Long?,
    val lessonNumber: Int?,
    val lessonTitle: String?,
    val questionType: QuestionType,
    val difficulty: QuestionDifficulty,
    val questionText: String,
    val basePoints: Double,
    val hint: String?,
    val imageUrl: String?,
    val isAutoGraded: Boolean,
    val shuffleOptions: Boolean,
    val allowPartialCredit: Boolean,
    val correctBoolean: Boolean?,
    val caseSensitive: Boolean,
    val normalizeArabic: Boolean,
    val normalizeCopticDiacritics: Boolean,
    val allowedFileTypes: String?,
    val maxAudioDurationSeconds: Int?,
    val options: List<SaveBankQuestionOptionParam>,
    val acceptedAnswers: List<SaveBankQuestionAcceptedAnswerParam>
)
