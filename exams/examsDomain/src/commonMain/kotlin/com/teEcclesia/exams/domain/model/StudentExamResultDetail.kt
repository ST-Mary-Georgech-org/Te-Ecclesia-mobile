package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class StudentExamResultDetail(
    val examId: Long,
    val examTitle: String,
    val examType: ExamType,
    val attemptId: String?,
    val resultStatus: StudentResultStatus,
    val resultVisibilityMode: ResultVisibilityMode,
    val showCorrectAnswers: Boolean,
    val gradingStatus: SubmissionGradingStatus?,
    val earnedScore: Double?,
    val maxPossibleScore: Double?,
    val percentage: Double?,
    val passingScore: Double?,
    val passed: Boolean?,
    val graderNotes: String?,
    val submittedAt: LocalDateTime?,
    val gradedAt: LocalDateTime?,
    val resultsPublishedAt: LocalDateTime,
    val questions: List<StudentResultQuestionReview>
)
