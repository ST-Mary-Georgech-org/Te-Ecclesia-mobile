package com.teEcclesia.exams.presentation.api

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.teEcclesia.exams.api.AddEditBankQuestionRoute
import com.teEcclesia.exams.api.AddExamRoute
import com.teEcclesia.exams.api.AdminExamInsightsRoute
import com.teEcclesia.exams.api.AdminExamLevelsRoute
import com.teEcclesia.exams.api.AdminExamManagersRoute
import com.teEcclesia.exams.api.AdminExamSubmissionsRoute
import com.teEcclesia.exams.api.AdminGradeSubmissionRoute
import com.teEcclesia.exams.api.AdminImportDirectGradesRoute
import com.teEcclesia.exams.api.AdminImportManualGradesRoute
import com.teEcclesia.exams.api.AdminImportQuestionsRoute
import com.teEcclesia.exams.api.AdminLevelExamsRoute
import com.teEcclesia.exams.api.ExamsFeatureApi
import com.teEcclesia.exams.api.ManageTopicsRoute
import com.teEcclesia.exams.api.MyExamsRoute
import com.teEcclesia.exams.api.StudentExamResultRoute
import com.teEcclesia.exams.api.TakeExamRoute
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.AddEditBankQuestionScreen
import com.teEcclesia.exams.presentation.screen.addExam.AddExamScreen
import com.teEcclesia.exams.presentation.screen.adminExamInsights.AdminExamInsightsScreen
import com.teEcclesia.exams.presentation.screen.adminExamLevels.AdminExamLevelsScreen
import com.teEcclesia.exams.presentation.screen.adminExamManagers.AdminExamManagersScreen
import com.teEcclesia.exams.presentation.screen.adminExamSubmissions.AdminExamSubmissionsScreen
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.AdminGradeSubmissionScreen
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.AdminImportDirectGradesScreen
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.AdminImportManualGradesScreen
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.AdminImportQuestionsScreen
import com.teEcclesia.exams.presentation.screen.adminLevelExams.AdminLevelExamsScreen
import com.teEcclesia.exams.presentation.screen.manageTopics.ManageTopicsScreen
import com.teEcclesia.exams.presentation.screen.myExams.MyExamsScreen
import com.teEcclesia.exams.presentation.screen.studentExamResult.StudentExamResultScreen
import com.teEcclesia.exams.presentation.screen.takeExam.TakeExamScreen

class ExamsFeatureApiImpl : ExamsFeatureApi {
    override fun invoke(): (NavKey) -> NavEntry<NavKey> {
        return entryProvider {
            entry<AdminExamLevelsRoute> { AdminExamLevelsScreen() }
            entry<AdminLevelExamsRoute> { key ->
                AdminLevelExamsScreen(levelId = key.levelId, levelName = key.levelName)
            }
            entry<AddExamRoute> { key ->
                AddExamScreen(levelId = key.levelId, levelName = key.levelName, examId = key.examId)
            }
            entry<AddEditBankQuestionRoute> { key ->
                AddEditBankQuestionScreen(
                    levelId = key.levelId,
                    levelName = key.levelName,
                    questionId = key.questionId
                )
            }
            entry<AdminExamSubmissionsRoute> { key ->
                AdminExamSubmissionsScreen(examId = key.examId, examTitle = key.examTitle)
            }
            entry<AdminGradeSubmissionRoute> { key ->
                AdminGradeSubmissionScreen(
                    examId = key.examId,
                    attemptId = key.attemptId,
                    studentName = key.studentName
                )
            }
            entry<MyExamsRoute> { MyExamsScreen() }
            entry<TakeExamRoute> { key ->
                TakeExamScreen(
                    examId = key.examId,
                    examTitle = key.examTitle,
                    isPreview = key.isPreview
                )
            }
            entry<ManageTopicsRoute> { key ->
                ManageTopicsScreen(levelId = key.levelId, levelName = key.levelName)
            }
            entry<AdminExamManagersRoute> { AdminExamManagersScreen() }
            entry<AdminExamInsightsRoute> { key ->
                AdminExamInsightsScreen(
                    examId = key.examId,
                    examTitle = key.examTitle,
                    examType = key.examType
                )
            }
            entry<AdminImportDirectGradesRoute> { key ->
                AdminImportDirectGradesScreen(
                    examId = key.examId,
                    examTitle = key.examTitle,
                    maxScore = key.maxScore
                )
            }
            entry<AdminImportManualGradesRoute> { key ->
                AdminImportManualGradesScreen(
                    examId = key.examId,
                    examTitle = key.examTitle
                )
            }
            entry<AdminImportQuestionsRoute> { key ->
                AdminImportQuestionsScreen(levelId = key.levelId, levelName = key.levelName)
            }
            entry<StudentExamResultRoute> { key ->
                StudentExamResultScreen(examId = key.examId, examTitle = key.examTitle)
            }
        }
    }
}
