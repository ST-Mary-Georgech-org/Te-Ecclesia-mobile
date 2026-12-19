package com.teEcclesia.exams.presentation.di

import com.teEcclesia.exams.api.ExamsFeatureApi
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.presentation.api.ExamsFeatureApiImpl
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.AddEditBankQuestionViewModel
import com.teEcclesia.exams.presentation.screen.addExam.AddExamViewModel
import com.teEcclesia.exams.presentation.screen.adminExamInsights.AdminExamInsightsViewModel
import com.teEcclesia.exams.presentation.screen.adminExamLevels.AdminExamLevelsViewModel
import com.teEcclesia.exams.presentation.screen.adminExamManagers.AdminExamManagersViewModel
import com.teEcclesia.exams.presentation.screen.adminExamSubmissions.AdminExamSubmissionsViewModel
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.AdminGradeSubmissionViewModel
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.AdminImportDirectGradesViewModel
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.AdminImportManualGradesViewModel
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.AdminImportQuestionsViewModel
import com.teEcclesia.exams.presentation.screen.adminLevelExams.AdminLevelExamsViewModel
import com.teEcclesia.exams.presentation.screen.manageTopics.ManageTopicsViewModel
import com.teEcclesia.exams.presentation.screen.myExams.MyExamsViewModel
import com.teEcclesia.exams.presentation.screen.studentExamResult.StudentExamResultViewModel
import com.teEcclesia.exams.presentation.screen.takeExam.TakeExamViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val examsPresentationModule = module {
    single<ExamsFeatureApi> { ExamsFeatureApiImpl() }
    viewModel { AdminExamLevelsViewModel(get(), get()) }
    viewModel { (levelId: Long, levelName: String) ->
        AdminLevelExamsViewModel(
            levelId = levelId,
            levelName = levelName,
            examRepository = get(),
            authorizationService = get()
        )
    }
    viewModel { params ->
        AddExamViewModel(
            levelId = params.get(0),
            levelName = params.get(1),
            examId = params.values.getOrNull(2) as? Long,
            examRepository = get(),
            lookupRepository = get(),
            profileRepository = get(),
            attendanceRepository = get()
        )
    }
    viewModel { params ->
        AddEditBankQuestionViewModel(
            levelId = params.get(0),
            levelName = params.get(1),
            questionId = params.values.getOrNull(2) as? Long,
            examRepository = get()
        )
    }
    viewModel { (examId: Long, examTitle: String) ->
        AdminExamSubmissionsViewModel(
            examId = examId,
            examTitle = examTitle,
            examRepository = get()
        )
    }
    viewModel { (examId: Long, attemptId: String, studentName: String) ->
        AdminGradeSubmissionViewModel(
            examId = examId,
            attemptId = attemptId,
            studentName = studentName,
            examRepository = get()
        )
    }
    viewModel { MyExamsViewModel(get(), get()) }
    viewModel { params ->
        TakeExamViewModel(
            examId = params.get(0),
            examTitle = params.get(1),
            isPreview = params.values.getOrNull(2) as? Boolean ?: false,
            examRepository = get(),
            appFlavorConfig = get()
        )
    }
    viewModel { (levelId: Long, levelName: String) ->
        ManageTopicsViewModel(
            levelId = levelId,
            levelName = levelName,
            examRepository = get()
        )
    }
    viewModel { AdminExamManagersViewModel(get(), get()) }
    viewModel { (examId: Long, examTitle: String, examType: ExamType) ->
        AdminExamInsightsViewModel(
            examId = examId,
            examTitle = examTitle,
            examType = examType,
            examRepository = get(),
            lookupRepository = get()
        )
    }
    viewModel { (examId: Long, examTitle: String, maxScore: Double) ->
        AdminImportDirectGradesViewModel(
            examId = examId,
            examTitle = examTitle,
            maxScore = maxScore,
            examRepository = get()
        )
    }
    viewModel { (examId: Long, examTitle: String) ->
        AdminImportManualGradesViewModel(
            examId = examId,
            examTitle = examTitle,
            examRepository = get()
        )
    }
    viewModel { (levelId: Long, levelName: String) ->
        AdminImportQuestionsViewModel(
            levelId = levelId,
            levelName = levelName,
            examRepository = get()
        )
    }
    viewModel { (examId: Long, examTitle: String) ->
        StudentExamResultViewModel(
            examId = examId,
            examTitle = examTitle,
            examRepository = get()
        )
    }
}
