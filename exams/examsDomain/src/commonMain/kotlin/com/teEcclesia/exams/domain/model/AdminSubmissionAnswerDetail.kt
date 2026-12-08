package com.teEcclesia.exams.domain.model

data class AdminSubmissionAnswerDetail(
    val answerId: Long,
    val questionId: Long,
    val questionOrder: Int,
    val questionType: QuestionType,
    val difficulty: QuestionDifficulty,
    val questionText: String,
    val questionImageUrl: String?,
    val maxPoints: Double,
    val isAutoGraded: Boolean,
    val gradingStatus: AnswerGradingStatus,
    val isCorrect: Boolean?,
    val earnedPoints: Double?,
    val graderFeedback: String?,
    val studentAnswerText: String?,
    val studentSelectedBoolean: Boolean?,
    val correctBoolean: Boolean?,
    val acceptedAnswers: List<String>,
    val options: List<AdminAnswerOptionReview>,
    val blankReviews: List<AdminBlankAnswerReview>,
    val fileUrl: String?,
    val fileName: String?,
    val fileMimeType: String?,
    val fileSizeBytes: Long?,
    val audioDurationSeconds: Int?
)
