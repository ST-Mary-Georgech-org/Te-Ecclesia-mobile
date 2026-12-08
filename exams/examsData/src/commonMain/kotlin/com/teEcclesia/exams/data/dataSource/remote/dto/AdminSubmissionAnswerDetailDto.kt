package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminSubmissionAnswerDetail
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminSubmissionAnswerDetailDto(
    @SerialName("answerId")
    val answerId: Long,
    @SerialName("questionId")
    val questionId: Long,
    @SerialName("questionOrder")
    val questionOrder: Int,
    @SerialName("questionType")
    val questionType: QuestionType,
    @SerialName("difficulty")
    val difficulty: QuestionDifficulty,
    @SerialName("questionText")
    val questionText: String,
    @SerialName("questionImageUrl")
    val questionImageUrl: String?,
    @SerialName("maxPoints")
    val maxPoints: Double,
    @SerialName("isAutoGraded")
    val isAutoGraded: Boolean,
    @SerialName("gradingStatus")
    val gradingStatus: AnswerGradingStatus,
    @SerialName("isCorrect")
    val isCorrect: Boolean?,
    @SerialName("earnedPoints")
    val earnedPoints: Double?,
    @SerialName("graderFeedback")
    val graderFeedback: String?,
    @SerialName("studentAnswerText")
    val studentAnswerText: String?,
    @SerialName("studentSelectedBoolean")
    val studentSelectedBoolean: Boolean?,
    @SerialName("correctBoolean")
    val correctBoolean: Boolean?,
    @SerialName("acceptedAnswers")
    val acceptedAnswers: List<String>,
    @SerialName("options")
    val options: List<AdminAnswerOptionReviewDto>,
    @SerialName("blankReviews")
    val blankReviews: List<AdminBlankAnswerReviewDto>,
    @SerialName("fileUrl")
    val fileUrl: String?,
    @SerialName("fileName")
    val fileName: String?,
    @SerialName("fileMimeType")
    val fileMimeType: String?,
    @SerialName("fileSizeBytes")
    val fileSizeBytes: Long?,
    @SerialName("audioDurationSeconds")
    val audioDurationSeconds: Int?
)

fun AdminSubmissionAnswerDetailDto.toDomain() = AdminSubmissionAnswerDetail(
    answerId = answerId,
    questionId = questionId,
    questionOrder = questionOrder,
    questionType = questionType,
    difficulty = difficulty,
    questionText = questionText,
    questionImageUrl = questionImageUrl?.ifEmpty { null },
    maxPoints = maxPoints,
    isAutoGraded = isAutoGraded,
    gradingStatus = gradingStatus,
    isCorrect = isCorrect,
    earnedPoints = earnedPoints,
    graderFeedback = graderFeedback?.ifEmpty { null },
    studentAnswerText = studentAnswerText?.ifEmpty { null },
    studentSelectedBoolean = studentSelectedBoolean,
    correctBoolean = correctBoolean,
    acceptedAnswers = acceptedAnswers,
    options = options.map { it.toDomain() },
    blankReviews = blankReviews.map { it.toDomain() },
    fileUrl = fileUrl?.ifEmpty { null },
    fileName = fileName?.ifEmpty { null },
    fileMimeType = fileMimeType?.ifEmpty { null },
    fileSizeBytes = fileSizeBytes,
    audioDurationSeconds = audioDurationSeconds
)
