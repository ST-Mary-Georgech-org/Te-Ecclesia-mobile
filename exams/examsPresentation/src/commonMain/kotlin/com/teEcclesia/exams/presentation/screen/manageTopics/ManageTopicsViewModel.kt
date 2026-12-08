package com.teEcclesia.exams.presentation.screen.manageTopics

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.repository.ExamRepository
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_delete_lesson
import teecclesia.designsystem.generated.resources.failed_to_delete_topic
import teecclesia.designsystem.generated.resources.failed_to_load_topics
import teecclesia.designsystem.generated.resources.failed_to_save_lesson
import teecclesia.designsystem.generated.resources.failed_to_save_topic
import teecclesia.designsystem.generated.resources.lesson_deleted_successfully
import teecclesia.designsystem.generated.resources.lesson_saved_successfully
import teecclesia.designsystem.generated.resources.topic_deleted_successfully
import teecclesia.designsystem.generated.resources.topic_saved_successfully

class ManageTopicsViewModel(
    private val levelId: Long,
    levelName: String,
    private val examRepository: ExamRepository
) : BaseViewModel<ManageTopicsUiState>(
    ManageTopicsUiState(levelId = levelId, levelName = levelName)
),
    ManageTopicsInteractionListener {

    init {
        loadTopics(isRefresh = false)
    }

    private fun loadTopics(isRefresh: Boolean) {
        updateState {
            it.copy(
                isLoading = !isRefresh && it.topics.isEmpty(),
                isRefreshing = isRefresh,
                isError = false
            )
        }
        launch(
            block = {
                val topics = examRepository.getTopics(levelId)
                updateState { current ->
                    current.copy(
                        topics = topics,
                        isLoading = false,
                        isRefreshing = false,
                        isError = false
                    )
                }
            },
            onException = { throwable ->
                updateState {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isError = it.topics.isEmpty()
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_topics),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickBack() {
        popBackStack(TOPICS_UPDATED to state.value.hasChanges)
    }

    override fun onReload() {
        loadTopics(isRefresh = true)
    }

    override fun onNewTopicNameChange(name: String) {
        updateState { it.copy(newTopicName = name) }
    }

    override fun onClickAddTopic() {
        val trimmed = state.value.newTopicName.trim()
        if (trimmed.isEmpty() || state.value.isSavingTopic) return
        updateState { it.copy(isSavingTopic = true) }
        launch(
            block = {
                val created = examRepository.createTopic(levelId, trimmed)
                updateState { current ->
                    current.copy(
                        topics = current.topics + created,
                        newTopicName = "",
                        isSavingTopic = false,
                        expandedTopicId = created.id,
                        newLessonNumberText = "1",
                        newLessonTitle = "",
                        editingLesson = null,
                        editingLessonNumberText = "",
                        editingLessonTitle = "",
                        hasChanges = true
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.topic_saved_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isSavingTopic = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_topic),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onStartEditTopic(topic: QuestionTopic) {
        updateState { current ->
            val shouldExpand = current.expandedTopicId != topic.id
            val nextNumber = ((topic.lessons.maxOfOrNull { it.lessonNumber } ?: 0) + 1).toString()
            current.copy(
                editingTopic = topic,
                editingTopicName = topic.name,
                expandedTopicId = topic.id,
                newLessonNumberText = if (shouldExpand) nextNumber else current.newLessonNumberText,
                newLessonTitle = if (shouldExpand) "" else current.newLessonTitle,
                editingLesson = if (shouldExpand) null else current.editingLesson,
                editingLessonNumberText = if (shouldExpand) "" else current.editingLessonNumberText,
                editingLessonTitle = if (shouldExpand) "" else current.editingLessonTitle
            )
        }
    }

    override fun onEditingTopicNameChange(name: String) {
        updateState { it.copy(editingTopicName = name) }
    }

    override fun onCancelEditTopic() {
        updateState { it.copy(editingTopic = null, editingTopicName = "") }
    }

    override fun onConfirmEditTopic() {
        val target = state.value.editingTopic ?: return
        val trimmed = state.value.editingTopicName.trim()
        if (trimmed.isEmpty() || state.value.isSavingTopic) return
        updateState { it.copy(isSavingTopic = true) }
        launch(
            block = {
                val updated = examRepository.updateTopic(levelId, target.id, trimmed)
                updateState { current ->
                    current.copy(
                        topics = current.topics.map { if (it.id == updated.id) updated else it },
                        editingTopic = null,
                        editingTopicName = "",
                        isSavingTopic = false,
                        hasChanges = true
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.topic_saved_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isSavingTopic = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_topic),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onRequestDeleteTopic(topic: QuestionTopic) {
        updateState { it.copy(topicPendingDelete = topic) }
    }

    override fun onConfirmDeleteTopic() {
        val target = state.value.topicPendingDelete ?: return
        updateState { it.copy(topicPendingDelete = null) }
        launch(
            block = {
                examRepository.deleteTopic(levelId, target.id)
                updateState { current ->
                    current.copy(
                        topics = current.topics.filterNot { it.id == target.id },
                        expandedTopicId = if (current.expandedTopicId == target.id) null else current.expandedTopicId,
                        hasChanges = true
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.topic_deleted_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_topic),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissDeleteTopic() {
        updateState { it.copy(topicPendingDelete = null) }
    }

    override fun onToggleExpandTopic(topic: QuestionTopic) {
        updateState { current ->
            if (current.expandedTopicId == topic.id) {
                current.copy(
                    expandedTopicId = null,
                    newLessonNumberText = "",
                    newLessonTitle = "",
                    editingLesson = null,
                    editingLessonNumberText = "",
                    editingLessonTitle = ""
                )
            } else {
                val nextNumber = (topic.lessons.maxOfOrNull { it.lessonNumber } ?: 0) + 1
                current.copy(
                    expandedTopicId = topic.id,
                    newLessonNumberText = nextNumber.toString(),
                    newLessonTitle = "",
                    editingLesson = null,
                    editingLessonNumberText = "",
                    editingLessonTitle = ""
                )
            }
        }
    }

    override fun onNewLessonNumberChange(numberText: String) {
        updateState { it.copy(newLessonNumberText = numberText.filter { ch -> ch.isDigit() }) }
    }

    override fun onNewLessonTitleChange(title: String) {
        updateState { it.copy(newLessonTitle = title) }
    }

    override fun onClickAddLesson() {
        val current = state.value
        val topicId = current.expandedTopicId ?: return
        val lessonNumber = current.newLessonNumberText.toIntOrNull()?.takeIf { it > 0 } ?: return
        if (current.isSavingLesson) return
        val title = current.newLessonTitle.trim().ifEmpty { null }
        updateState { it.copy(isSavingLesson = true) }
        launch(
            block = {
                val created = examRepository.createTopicLesson(levelId, topicId, lessonNumber, title)
                updateState { stateNow ->
                    val updatedTopics = stateNow.topics.map { topic ->
                        if (topic.id == topicId) {
                            topic.copy(lessons = (topic.lessons + created).sortedBy { it.lessonNumber })
                        } else {
                            topic
                        }
                    }
                    val updatedTopic = updatedTopics.firstOrNull { it.id == topicId }
                    val nextNumber = (updatedTopic?.lessons?.maxOfOrNull { it.lessonNumber } ?: 0) + 1
                    stateNow.copy(
                        topics = updatedTopics,
                        newLessonNumberText = nextNumber.toString(),
                        newLessonTitle = "",
                        isSavingLesson = false,
                        hasChanges = true
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.lesson_saved_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isSavingLesson = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_lesson),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onStartEditLesson(lesson: QuestionTopicLesson) {
        updateState {
            it.copy(
                editingLesson = lesson,
                editingLessonNumberText = lesson.lessonNumber.toString(),
                editingLessonTitle = lesson.title.orEmpty()
            )
        }
    }

    override fun onEditingLessonNumberChange(numberText: String) {
        updateState { it.copy(editingLessonNumberText = numberText.filter { ch -> ch.isDigit() }) }
    }

    override fun onEditingLessonTitleChange(title: String) {
        updateState { it.copy(editingLessonTitle = title) }
    }

    override fun onCancelEditLesson() {
        updateState {
            it.copy(
                editingLesson = null,
                editingLessonNumberText = "",
                editingLessonTitle = ""
            )
        }
    }

    override fun onConfirmEditLesson() {
        val current = state.value
        val target = current.editingLesson ?: return
        val lessonNumber = current.editingLessonNumberText.toIntOrNull()?.takeIf { it > 0 } ?: return
        if (current.isSavingLesson) return
        val title = current.editingLessonTitle.trim().ifEmpty { null }
        updateState { it.copy(isSavingLesson = true) }
        launch(
            block = {
                val updated = examRepository.updateTopicLesson(
                    levelId = levelId,
                    topicId = target.topicId,
                    lessonId = target.id,
                    lessonNumber = lessonNumber,
                    title = title
                )
                updateState { stateNow ->
                    val updatedTopics = stateNow.topics.map { topic ->
                        if (topic.id == target.topicId) {
                            val updatedLessons = topic.lessons
                                .map { if (it.id == updated.id) updated else it }
                                .sortedBy { it.lessonNumber }
                            topic.copy(lessons = updatedLessons)
                        } else {
                            topic
                        }
                    }
                    stateNow.copy(
                        topics = updatedTopics,
                        editingLesson = null,
                        editingLessonNumberText = "",
                        editingLessonTitle = "",
                        isSavingLesson = false,
                        hasChanges = true
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.lesson_saved_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isSavingLesson = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_lesson),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onRequestDeleteLesson(lesson: QuestionTopicLesson) {
        updateState { it.copy(lessonPendingDelete = lesson) }
    }

    override fun onConfirmDeleteLesson() {
        val target = state.value.lessonPendingDelete ?: return
        updateState { it.copy(lessonPendingDelete = null) }
        launch(
            block = {
                examRepository.deleteTopicLesson(levelId, target.topicId, target.id)
                updateState { stateNow ->
                    val updatedTopics = stateNow.topics.map { topic ->
                        if (topic.id == target.topicId) {
                            topic.copy(lessons = topic.lessons.filterNot { it.id == target.id })
                        } else {
                            topic
                        }
                    }
                    stateNow.copy(
                        topics = updatedTopics,
                        hasChanges = true
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.lesson_deleted_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_lesson),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissDeleteLesson() {
        updateState { it.copy(lessonPendingDelete = null) }
    }

    companion object {
        const val TOPICS_UPDATED = "topics_updated"
    }
}
