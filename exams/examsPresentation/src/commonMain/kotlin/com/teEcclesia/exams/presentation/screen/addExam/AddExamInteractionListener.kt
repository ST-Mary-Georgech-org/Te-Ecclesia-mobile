package com.teEcclesia.exams.presentation.screen.addExam

import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.lookups.domain.model.LookupResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

interface AddExamInteractionListener {
    fun onClickBack()
    fun onReload()
    fun onTitleChange(title: String)
    fun onDescriptionChange(description: String)
    fun onClickSelectYears()
    fun onDismissYearsSheet()
    fun onToggleYear(year: LookupResponse)
    fun onRemoveYear(year: LookupResponse)
    fun onLoadMoreYears()
    fun onRetryLoadYears()
    fun onClickStartDate()
    fun onStartDateSelected(date: LocalDate)
    fun onDismissStartDate()
    fun onClickStartTime()
    fun onStartTimeSelected(time: LocalTime)
    fun onDismissStartTime()
    fun onClickEndDate()
    fun onEndDateSelected(date: LocalDate)
    fun onDismissEndDate()
    fun onClickEndTime()
    fun onEndTimeSelected(time: LocalTime)
    fun onDismissEndTime()
    fun onClickDefaultTopic()
    fun onSelectDefaultTopic(topic: QuestionTopic?)
    fun onDismissDefaultTopicSheet()
    fun onTotalScoreChange(text: String)
    fun onShuffleQuestionsChange(shuffle: Boolean)
    fun onClickAddBlueprintRule()
    fun onClickPinQuestion()
    fun onMoveStructureItemUp(localId: Int)
    fun onMoveStructureItemDown(localId: Int)
    fun onRemoveStructureItem(localId: Int)
    fun onRuleCountChange(localId: Int, count: Int)
    fun onClickRuleTopic(localId: Int)
    fun onSelectRuleTopic(topic: QuestionTopic?)
    fun onDismissRuleTopicSheet()
    fun onClickRuleLessons(localId: Int)
    fun onToggleRuleLesson(lesson: QuestionTopicLesson)
    fun onSelectAllRuleLessons()
    fun onDismissRuleLessonsSheet()
    fun onClickRuleType(localId: Int)
    fun onSelectRuleType(type: QuestionType?)
    fun onDismissRuleTypeSheet()
    fun onClickRuleDifficulty(localId: Int)
    fun onSelectRuleDifficulty(difficulty: QuestionDifficulty?)
    fun onDismissRuleDifficultySheet()
    fun onDismissPinSheet()
    fun onPinSearchQueryChange(query: String)
    fun onPinTopicFilterChange(topic: QuestionTopic?)
    fun onSelectPinQuestion(question: AdminBankQuestionSummary)
    fun onLoadMorePinQuestions()
    fun onRetryPinQuestions()
    fun onClickSave()
}
