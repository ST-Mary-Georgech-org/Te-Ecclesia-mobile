package com.teEcclesia.exams.presentation.screen.adminLevelExams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.screen.adminLevelExams.components.BankFiltersBar
import com.teEcclesia.exams.presentation.screen.adminLevelExams.components.BankQuestionCard
import com.teEcclesia.exams.presentation.shared.components.DifficultyPickerSheet
import com.teEcclesia.exams.presentation.shared.components.ExamConfirmDialog
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCard
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.exams.presentation.shared.components.LessonPickerSheet
import com.teEcclesia.exams.presentation.shared.components.QuestionTypePickerSheet
import com.teEcclesia.exams.presentation.shared.components.TopicPickerSheet
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.materials.api.MaterialsFeatureApi
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_lessons
import teecclesia.designsystem.generated.resources.all_topics
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.delete_question_confirm_message
import teecclesia.designsystem.generated.resources.delete_question_confirm_title
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.exam_type_direct_grade
import teecclesia.designsystem.generated.resources.export_level_excel
import teecclesia.designsystem.generated.resources.failed_to_load_bank_questions
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.import_from_excel
import teecclesia.designsystem.generated.resources.lessons
import teecclesia.designsystem.generated.resources.no_bank_questions_found
import teecclesia.designsystem.generated.resources.no_exams_found
import teecclesia.designsystem.generated.resources.pending_review_count_badge
import teecclesia.designsystem.generated.resources.preview_as_student
import teecclesia.designsystem.generated.resources.question_points_badge
import teecclesia.designsystem.generated.resources.results_published_badge
import teecclesia.designsystem.generated.resources.submissions_count_badge
import teecclesia.designsystem.generated.resources.topics

@Composable
fun AdminLevelExamsScreen(
    levelId: Long,
    levelName: String,
    viewModel: AdminLevelExamsViewModel = koinViewModel(
        parameters = { parametersOf(levelId, levelName) }
    ),
    materialsFeatureApi: MaterialsFeatureApi = koinInject()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminLevelExamsContent(
        state = state,
        listener = viewModel,
        materialsTabContent = {
            materialsFeatureApi.AdminLevelMaterialsTabContent(
                levelId = state.levelId,
                levelName = state.levelName,
                modifier = Modifier.weight(1f)
            )
        }
    )
}

@Composable
private fun AdminLevelExamsContent(
    state: AdminLevelExamsUiState,
    listener: AdminLevelExamsInteractionListener,
    materialsTabContent: @Composable ColumnScope.() -> Unit
) {
    val isRefreshing = when (state.selectedTab) {
        AdminLevelTab.MATERIALS -> false
        AdminLevelTab.EXAMS -> state.isRefreshing
        AdminLevelTab.QUESTION_BANK -> state.isRefreshingBank
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = state.levelName,
            onClickBack = listener::onClickBack,
            onAddClick = listener::onClickPrimaryAdd
        )

        if (state.availableTabs.size > 1) {
            AppSegmentedControl(
                options = state.availableTabs,
                selectedOption = state.selectedTab,
                onOptionSelected = listener::onSelectTab,
                getName = { toLabelResource() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        when (state.selectedTab) {
            AdminLevelTab.MATERIALS -> materialsTabContent()

            AdminLevelTab.EXAMS -> PullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = listener::onReload,
                modifier = Modifier.weight(1f)
            ) {
                AdminExamsTabContent(
                    state = state,
                    listener = listener,
                    modifier = Modifier.fillMaxSize()
                )
            }

            AdminLevelTab.QUESTION_BANK -> PullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = listener::onReload,
                modifier = Modifier.weight(1f)
            ) {
                AdminQuestionBankTabContent(
                    state = state,
                    listener = listener,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    TopicPickerSheet(
        isVisible = state.isTopicFilterSheetVisible,
        title = stringResource(Res.string.topics),
        topics = state.topics,
        selectedTopic = state.selectedTopicFilter,
        nullOptionLabel = stringResource(Res.string.all_topics),
        onSelectTopic = listener::onSelectTopicFilter,
        onDismiss = listener::onDismissTopicFilterSheet,
        onManageTopicsClick = listener::onClickManageTopics
    )

    LessonPickerSheet(
        isVisible = state.isLessonFilterSheetVisible,
        title = stringResource(Res.string.lessons),
        lessons = state.selectedTopicFilter?.lessons.orEmpty(),
        selectedLesson = state.selectedLessonFilter,
        nullOptionLabel = stringResource(Res.string.all_lessons),
        onSelectLesson = listener::onSelectLessonFilter,
        onDismiss = listener::onDismissLessonFilterSheet
    )

    QuestionTypePickerSheet(
        isVisible = state.isTypeFilterSheetVisible,
        selectedType = state.selectedTypeFilter,
        includeAllOption = true,
        onSelectType = listener::onSelectTypeFilter,
        onDismiss = listener::onDismissTypeFilterSheet
    )

    DifficultyPickerSheet(
        isVisible = state.isDifficultyFilterSheetVisible,
        selectedDifficulty = state.selectedDifficultyFilter,
        includeAllOption = true,
        onSelectDifficulty = listener::onSelectDifficultyFilter,
        onDismiss = listener::onDismissDifficultyFilterSheet
    )

    ExamConfirmDialog(
        isVisible = state.questionPendingDelete != null,
        title = stringResource(Res.string.delete_question_confirm_title),
        message = stringResource(Res.string.delete_question_confirm_message),
        confirmText = stringResource(Res.string.delete),
        onConfirm = listener::onConfirmDeleteBankQuestion,
        onDismiss = listener::onDismissDeleteBankQuestion,
        isDestructive = true
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminExamsTabContent(
    state: AdminLevelExamsUiState,
    listener: AdminLevelExamsInteractionListener,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.exams,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreExams
    )

    when {
        state.isLoading -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(5) { ExamSummaryCardShimmer() }
            }
        }

        state.isError && state.exams.isEmpty() -> {
            ExamsErrorState(
                message = stringResource(Res.string.failed_to_load_exams),
                onRetry = listener::onReload,
                modifier = modifier
            )
        }

        state.exams.isEmpty() -> {
            ExamsEmptyState(
                message = stringResource(Res.string.no_exams_found),
                modifier = modifier
            )
        }

        else -> {
            Column(modifier = modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.export_level_excel),
                        state = if (state.isExportingLevelExcel) AppButtonState.Loading else AppButtonState.Enabled,
                        onClick = listener::onClickExportLevelExcel
                    )
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = state.exams, key = { it.id }) { exam ->
                        ExamSummaryCard(
                            title = exam.title,
                            description = exam.description,
                            startAt = exam.startAt,
                            endAt = exam.endAt,
                            statusText = stringResource(exam.status.toLabelResource()),
                            statusColor = exam.status.toBadgeColor(Theme.colorScheme),
                            onClick = { listener.onClickExam(exam) },
                            metadataContent = {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (exam.examType == ExamType.DIRECT_GRADE) {
                                        ExamTagBadge(
                                            text = stringResource(Res.string.exam_type_direct_grade),
                                            color = Theme.colorScheme.secondary
                                        )
                                    }
                                    if (exam.resultsPublished) {
                                        ExamTagBadge(
                                            text = stringResource(Res.string.results_published_badge),
                                            color = Theme.colorScheme.primary
                                        )
                                    }
                                    if (!exam.defaultTopicName.isNullOrBlank()) {
                                        ExamTagBadge(
                                            text = exam.defaultTopicName.orEmpty(),
                                            color = Theme.colorScheme.secondary
                                        )
                                    }
                                    ExamTagBadge(
                                        text = stringResource(
                                            Res.string.question_points_badge,
                                            exam.totalScore.formatScore()
                                        ),
                                        color = Theme.colorScheme.primary
                                    )
                                    ExamTagBadge(
                                        text = stringResource(
                                            Res.string.submissions_count_badge,
                                            exam.submissionCount
                                        ),
                                        color = Theme.colorScheme.onSurfaceVariant
                                    )
                                    if (exam.pendingReviewCount > 0) {
                                        ExamTagBadge(
                                            text = stringResource(
                                                Res.string.pending_review_count_badge,
                                                exam.pendingReviewCount
                                            ),
                                            color = Theme.colorScheme.tertiary
                                        )
                                    }
                                }
                            },
                            actionContent = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (exam.examType != ExamType.DIRECT_GRADE) {
                                        AppButton(
                                            type = AppButtonType.Secondary,
                                            size = AppButtonSize.Small,
                                            text = stringResource(Res.string.preview_as_student),
                                            onClick = { listener.onClickPreviewExam(exam) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    AppButton(
                                        type = AppButtonType.Secondary,
                                        size = AppButtonSize.Small,
                                        text = stringResource(Res.string.edit),
                                        onClick = { listener.onClickEditExam(exam) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        )
                    }

                    if (state.isLoadingMore) {
                        item(key = "loading_more_exams") { ExamsLoadingMoreItem() }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminQuestionBankTabContent(
    state: AdminLevelExamsUiState,
    listener: AdminLevelExamsInteractionListener,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.bankQuestions,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreBankQuestions
    )

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        BankFiltersBar(
            searchQuery = state.searchQuery,
            selectedTopic = state.selectedTopicFilter,
            selectedLesson = state.selectedLessonFilter,
            selectedType = state.selectedTypeFilter,
            selectedDifficulty = state.selectedDifficultyFilter,
            onSearchQueryChange = listener::onSearchQueryChange,
            onClickTopicFilter = listener::onClickTopicFilter,
            onClickLessonFilter = listener::onClickLessonFilter,
            onClickTypeFilter = listener::onClickTypeFilter,
            onClickDifficultyFilter = listener::onClickDifficultyFilter,
            onClickManageTopics = listener::onClickManageTopics,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.import_from_excel),
                onClick = listener::onClickImportQuestions
            )
        }

        when {
            state.isLoadingBank -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(5) { ExamSummaryCardShimmer() }
                }
            }

            state.isBankError && state.bankQuestions.isEmpty() -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_bank_questions),
                    onRetry = listener::onReload,
                    modifier = Modifier.weight(1f)
                )
            }

            state.bankQuestions.isEmpty() -> {
                ExamsEmptyState(
                    message = stringResource(Res.string.no_bank_questions_found),
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = state.bankQuestions, key = { it.id }) { question ->
                        BankQuestionCard(
                            question = question,
                            onClickEdit = { listener.onClickEditBankQuestion(question) },
                            onClickDelete = { listener.onRequestDeleteBankQuestion(question) }
                        )
                    }

                    if (state.isLoadingMoreBank) {
                        item(key = "loading_more_bank") { ExamsLoadingMoreItem() }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AdminLevelExamsScreenPreview() {
    Theme {
        AdminLevelExamsContent(
            state = AdminLevelExamsUiState(
                levelId = 1L,
                levelName = "المستوى الأول"
            ),
            listener = object : AdminLevelExamsInteractionListener {
                override fun onClickBack() = Unit
                override fun onSelectTab(tab: AdminLevelTab) = Unit
                override fun onClickPrimaryAdd() = Unit
                override fun onClickExam(exam: AdminExamSummary) = Unit
                override fun onClickPreviewExam(exam: AdminExamSummary) = Unit
                override fun onClickEditExam(exam: AdminExamSummary) = Unit
                override fun onClickEditBankQuestion(question: AdminBankQuestionSummary) = Unit
                override fun onReload() = Unit
                override fun onLoadMoreExams() = Unit
                override fun onLoadMoreBankQuestions() = Unit
                override fun onSearchQueryChange(query: String) = Unit
                override fun onClickTopicFilter() = Unit
                override fun onSelectTopicFilter(topic: QuestionTopic?) = Unit
                override fun onDismissTopicFilterSheet() = Unit
                override fun onClickLessonFilter() = Unit
                override fun onSelectLessonFilter(lesson: QuestionTopicLesson?) = Unit
                override fun onDismissLessonFilterSheet() = Unit
                override fun onClickTypeFilter() = Unit
                override fun onSelectTypeFilter(type: QuestionType?) = Unit
                override fun onDismissTypeFilterSheet() = Unit
                override fun onClickDifficultyFilter() = Unit
                override fun onSelectDifficultyFilter(difficulty: QuestionDifficulty?) = Unit
                override fun onDismissDifficultyFilterSheet() = Unit
                override fun onRequestDeleteBankQuestion(question: AdminBankQuestionSummary) = Unit
                override fun onConfirmDeleteBankQuestion() = Unit
                override fun onDismissDeleteBankQuestion() = Unit
                override fun onClickManageTopics() = Unit
                override fun onClickExportLevelExcel() = Unit
                override fun onClickImportQuestions() = Unit
            },
            materialsTabContent = {}
        )
    }
}
