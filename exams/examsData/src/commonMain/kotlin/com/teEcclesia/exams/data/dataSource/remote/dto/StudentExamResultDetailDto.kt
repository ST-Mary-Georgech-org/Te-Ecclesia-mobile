package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.domain.model.StudentExamResultDetail
import com.teEcclesia.exams.domain.model.StudentResultStatus
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentExamResultDetailDto(
    @SerialName("examId")
    val examId: Long,
    @SerialName("examTitle")
    val examTitle: String,
    @SerialName("examType")
    val examType: ExamType,
    @SerialName("attemptId")
    val attemptId: String?,
    @SerialName("resultStatus")
    val resultStatus: StudentResultStatus,
    @SerialName("resultVisibilityMode")
    val resultVisibilityMode: ResultVisibilityMode,
    @SerialName("showCorrectAnswers")
    val showCorrectAnswers: Boolean,
    @SerialName("gradingStatus")
    val gradingStatus: SubmissionGradingStatus?,
    @SerialName("earnedScore")
    val earnedScore: Double?,
    @SerialName("maxPossibleScore")
    val maxPossibleScore: Double?,
    @SerialName("percentage")
    val percentage: Double?,
    @SerialName("passingScore")
    val passingScore: Double?,
    @SerialName("passed")
    val passed: Boolean?,
    @SerialName("graderNotes")
    val graderNotes: String?,
    @SerialName("submittedAt")
    val submittedAt: String?,
    @SerialName("gradedAt")
    val gradedAt: String?,
    @SerialName("resultsPublishedAt")
    val resultsPublishedAt: String,
    @SerialName("questions")
    val questions: List<StudentResultQuestionReviewDto>
)

fun StudentExamResultDetailDto.toDomain() = StudentExamResultDetail(
    examId = examId,
    examTitle = examTitle,
    examType = examType,
    attemptId = attemptId?.ifEmpty { null },
    resultStatus = resultStatus,
    resultVisibilityMode = resultVisibilityMode,
    showCorrectAnswers = showCorrectAnswers,
    gradingStatus = gradingStatus,
    earnedScore = earnedScore,
    maxPossibleScore = maxPossibleScore,
    percentage = percentage,
    passingScore = passingScore,
    passed = passed,
    graderNotes = graderNotes?.ifEmpty { null },
    submittedAt = submittedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    gradedAt = gradedAt?.ifEmpty { null }?.toLocalDateTimeOrDefault(),
    resultsPublishedAt = resultsPublishedAt.toLocalDateTimeOrDefault(),
    questions = questions.map { it.toDomain() }
)
