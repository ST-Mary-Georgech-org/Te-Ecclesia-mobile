package com.teEcclesia.exams.domain.model

data class AdminBankQuestionDetail(
    val id: Long,
    val levelId: Long,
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
    val imagePath: String?,
    val imageUrl: String?,
    val isAutoGraded: Boolean,
    val shuffleOptions: Boolean,
    val allowPartialCredit: Boolean,
    val correctBoolean: Boolean?,
    val caseSensitive: Boolean,
    val normalizeArabic: Boolean,
    val allowedFileTypes: String?,
    val maxAudioDurationSeconds: Int?,
    val version: Int,
    val options: List<AdminBankQuestionOption>,
    val acceptedAnswers: List<AdminBankAcceptedAnswer>
)
