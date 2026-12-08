package com.teEcclesia.exams.presentation.screen.manageTopics

import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson

interface ManageTopicsInteractionListener {
    fun onClickBack()
    fun onReload()
    fun onNewTopicNameChange(name: String)
    fun onClickAddTopic()
    fun onStartEditTopic(topic: QuestionTopic)
    fun onEditingTopicNameChange(name: String)
    fun onCancelEditTopic()
    fun onConfirmEditTopic()
    fun onRequestDeleteTopic(topic: QuestionTopic)
    fun onConfirmDeleteTopic()
    fun onDismissDeleteTopic()
    fun onToggleExpandTopic(topic: QuestionTopic)
    fun onNewLessonNumberChange(numberText: String)
    fun onNewLessonTitleChange(title: String)
    fun onClickAddLesson()
    fun onStartEditLesson(lesson: QuestionTopicLesson)
    fun onEditingLessonNumberChange(numberText: String)
    fun onEditingLessonTitleChange(title: String)
    fun onCancelEditLesson()
    fun onConfirmEditLesson()
    fun onRequestDeleteLesson(lesson: QuestionTopicLesson)
    fun onConfirmDeleteLesson()
    fun onDismissDeleteLesson()
}
