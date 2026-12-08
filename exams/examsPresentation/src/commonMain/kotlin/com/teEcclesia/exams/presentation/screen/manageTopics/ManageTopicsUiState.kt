package com.teEcclesia.exams.presentation.screen.manageTopics

import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson

data class ManageTopicsUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val topics: List<QuestionTopic> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isError: Boolean = false,
    val newTopicName: String = "",
    val editingTopic: QuestionTopic? = null,
    val editingTopicName: String = "",
    val isSavingTopic: Boolean = false,
    val topicPendingDelete: QuestionTopic? = null,
    val expandedTopicId: Long? = null,
    val newLessonNumberText: String = "",
    val newLessonTitle: String = "",
    val editingLesson: QuestionTopicLesson? = null,
    val editingLessonNumberText: String = "",
    val editingLessonTitle: String = "",
    val isSavingLesson: Boolean = false,
    val lessonPendingDelete: QuestionTopicLesson? = null,
    val hasChanges: Boolean = false
)
