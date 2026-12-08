package com.teEcclesia.exams.presentation.screen.manageTopics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.presentation.screen.manageTopics.components.ManageTopicCard
import com.teEcclesia.exams.presentation.shared.components.ExamConfirmDialog
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_topic
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.delete_lesson_confirm
import teecclesia.designsystem.generated.resources.failed_to_load_topics
import teecclesia.designsystem.generated.resources.manage_topics
import teecclesia.designsystem.generated.resources.no_topics_found
import teecclesia.designsystem.generated.resources.topic_name_hint

@Composable
fun ManageTopicsScreen(
    levelId: Long,
    levelName: String,
    viewModel: ManageTopicsViewModel = koinViewModel(
        parameters = { parametersOf(levelId, levelName) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ManageTopicsContent(state = state, listener = viewModel)
}

@Composable
private fun ManageTopicsContent(
    state: ManageTopicsUiState,
    listener: ManageTopicsInteractionListener
) {
    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onReload,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScreenHeader(
                title = stringResource(Res.string.manage_topics),
                subtitle = state.levelName.ifBlank { null },
                onClickBack = listener::onClickBack
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = state.newTopicName,
                    onValueChange = listener::onNewTopicNameChange,
                    labelText = stringResource(Res.string.topic_name_hint),
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.add_topic),
                    state = when {
                        state.isSavingTopic -> AppButtonState.Loading
                        state.newTopicName.isBlank() -> AppButtonState.Disabled
                        else -> AppButtonState.Enabled
                    },
                    onClick = listener::onClickAddTopic
                )
            }

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(4) { ExamSummaryCardShimmer() }
                    }
                }

                state.isError && state.topics.isEmpty() -> {
                    ExamsErrorState(
                        message = stringResource(Res.string.failed_to_load_topics),
                        onRetry = listener::onReload,
                        modifier = Modifier.weight(1f)
                    )
                }

                state.topics.isEmpty() -> {
                    ExamsEmptyState(
                        message = stringResource(Res.string.no_topics_found),
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.topics,
                            key = { it.id }
                        ) { topic ->
                            ManageTopicCard(
                                topic = topic,
                                isEditing = state.editingTopic?.id == topic.id,
                                editingTopicName = state.editingTopicName,
                                isSavingTopic = state.isSavingTopic,
                                isExpanded = state.expandedTopicId == topic.id,
                                newLessonNumberText = state.newLessonNumberText,
                                newLessonTitle = state.newLessonTitle,
                                editingLesson = state.editingLesson,
                                editingLessonNumberText = state.editingLessonNumberText,
                                editingLessonTitle = state.editingLessonTitle,
                                isSavingLesson = state.isSavingLesson,
                                onStartEditTopic = { listener.onStartEditTopic(topic) },
                                onEditingTopicNameChange = listener::onEditingTopicNameChange,
                                onCancelEditTopic = listener::onCancelEditTopic,
                                onConfirmEditTopic = listener::onConfirmEditTopic,
                                onRequestDeleteTopic = { listener.onRequestDeleteTopic(topic) },
                                onToggleExpand = { listener.onToggleExpandTopic(topic) },
                                onNewLessonNumberChange = listener::onNewLessonNumberChange,
                                onNewLessonTitleChange = listener::onNewLessonTitleChange,
                                onClickAddLesson = listener::onClickAddLesson,
                                onStartEditLesson = listener::onStartEditLesson,
                                onEditingLessonNumberChange = listener::onEditingLessonNumberChange,
                                onEditingLessonTitleChange = listener::onEditingLessonTitleChange,
                                onCancelEditLesson = listener::onCancelEditLesson,
                                onConfirmEditLesson = listener::onConfirmEditLesson,
                                onRequestDeleteLesson = listener::onRequestDeleteLesson
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingTopic = state.topicPendingDelete
    ExamConfirmDialog(
        isVisible = pendingTopic != null,
        title = stringResource(Res.string.delete),
        message = pendingTopic?.name.orEmpty(),
        confirmText = stringResource(Res.string.delete),
        onConfirm = listener::onConfirmDeleteTopic,
        onDismiss = listener::onDismissDeleteTopic,
        isDestructive = true
    )

    ExamConfirmDialog(
        isVisible = state.lessonPendingDelete != null,
        title = stringResource(Res.string.delete),
        message = stringResource(Res.string.delete_lesson_confirm),
        confirmText = stringResource(Res.string.delete),
        onConfirm = listener::onConfirmDeleteLesson,
        onDismiss = listener::onDismissDeleteLesson,
        isDestructive = true
    )
}

@Preview
@Composable
private fun ManageTopicsScreenPreview() {
    Theme {
        ManageTopicsContent(
            state = ManageTopicsUiState(
                levelId = 1L,
                levelName = "المستوى الأول",
                isLoading = false,
                topics = listOf(
                    QuestionTopic(
                        id = 1L,
                        levelId = 1L,
                        name = "طقس",
                        lessons = listOf(
                            QuestionTopicLesson(id = 1L, topicId = 1L, lessonNumber = 1, title = "مقدمة")
                        )
                    ),
                    QuestionTopic(id = 2L, levelId = 1L, name = "ألحان", lessons = emptyList())
                ),
                expandedTopicId = 1L,
                newLessonNumberText = "2"
            ),
            listener = object : ManageTopicsInteractionListener {
                override fun onClickBack() = Unit
                override fun onReload() = Unit
                override fun onNewTopicNameChange(name: String) = Unit
                override fun onClickAddTopic() = Unit
                override fun onStartEditTopic(topic: QuestionTopic) = Unit
                override fun onEditingTopicNameChange(name: String) = Unit
                override fun onCancelEditTopic() = Unit
                override fun onConfirmEditTopic() = Unit
                override fun onRequestDeleteTopic(topic: QuestionTopic) = Unit
                override fun onConfirmDeleteTopic() = Unit
                override fun onDismissDeleteTopic() = Unit
                override fun onToggleExpandTopic(topic: QuestionTopic) = Unit
                override fun onNewLessonNumberChange(numberText: String) = Unit
                override fun onNewLessonTitleChange(title: String) = Unit
                override fun onClickAddLesson() = Unit
                override fun onStartEditLesson(lesson: QuestionTopicLesson) = Unit
                override fun onEditingLessonNumberChange(numberText: String) = Unit
                override fun onEditingLessonTitleChange(title: String) = Unit
                override fun onCancelEditLesson() = Unit
                override fun onConfirmEditLesson() = Unit
                override fun onRequestDeleteLesson(lesson: QuestionTopicLesson) = Unit
                override fun onConfirmDeleteLesson() = Unit
                override fun onDismissDeleteLesson() = Unit
            }
        )
    }
}
