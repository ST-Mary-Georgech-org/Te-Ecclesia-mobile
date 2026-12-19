package com.teEcclesia.exams.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class AddExamRoute(
    val levelId: Long,
    val levelName: String,
    val examId: Long? = null
) : NavKey

@Serializable
data object AdminExamLevelsRoute : NavKey

@Serializable
data class AdminLevelExamsRoute(
    val levelId: Long,
    val levelName: String
) : NavKey

@Serializable
data class AddEditBankQuestionRoute(
    val levelId: Long,
    val levelName: String,
    val questionId: Long? = null
) : NavKey

@Serializable
data class AdminExamSubmissionsRoute(
    val examId: Long,
    val examTitle: String
) : NavKey

@Serializable
data class AdminGradeSubmissionRoute(
    val examId: Long,
    val attemptId: String,
    val studentName: String
) : NavKey

@Serializable
data object MyExamsRoute : NavKey

@Serializable
data class TakeExamRoute(
    val examId: Long,
    val examTitle: String,
    val isPreview: Boolean = false
) : NavKey

@Serializable
data class ManageTopicsRoute(
    val levelId: Long,
    val levelName: String
) : NavKey

@Serializable
data object AdminExamManagersRoute : NavKey

@Serializable
data class AdminExamInsightsRoute(
    val examId: Long,
    val examTitle: String,
    val examType: String
) : NavKey

@Serializable
data class AdminImportDirectGradesRoute(
    val examId: Long,
    val examTitle: String,
    val maxScore: Double
) : NavKey

@Serializable
data class AdminImportManualGradesRoute(
    val examId: Long,
    val examTitle: String
) : NavKey

@Serializable
data class AdminImportQuestionsRoute(
    val levelId: Long,
    val levelName: String
) : NavKey

@Serializable
data class StudentExamResultRoute(
    val examId: Long,
    val examTitle: String
) : NavKey
