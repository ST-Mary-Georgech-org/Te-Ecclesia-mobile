package com.teEcclesia.exams.presentation.screen.adminLevelExams

import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType

interface AdminLevelExamsInteractionListener {
    fun onClickBack()
    fun onSelectTab(tab: AdminLevelTab)
    fun onClickPrimaryAdd()
    fun onClickExam(exam: AdminExamSummary)
    fun onClickPreviewExam(exam: AdminExamSummary)
    fun onClickEditExam(exam: AdminExamSummary)
    fun onClickEditBankQuestion(question: AdminBankQuestionSummary)
    fun onReload()
    fun onLoadMoreExams()
    fun onLoadMoreBankQuestions()
    fun onSearchQueryChange(query: String)
    fun onClickTopicFilter()
    fun onSelectTopicFilter(topic: QuestionTopic?)
    fun onDismissTopicFilterSheet()
    fun onClickLessonFilter()
    fun onSelectLessonFilter(lesson: QuestionTopicLesson?)
    fun onDismissLessonFilterSheet()
    fun onClickTypeFilter()
    fun onSelectTypeFilter(type: QuestionType?)
    fun onDismissTypeFilterSheet()
    fun onClickDifficultyFilter()
    fun onSelectDifficultyFilter(difficulty: QuestionDifficulty?)
    fun onDismissDifficultyFilterSheet()
    fun onRequestDeleteBankQuestion(question: AdminBankQuestionSummary)
    fun onConfirmDeleteBankQuestion()
    fun onDismissDeleteBankQuestion()
    fun onClickManageTopics()
    fun onClickExportLevelExcel()
    fun onClickImportQuestions()
}
