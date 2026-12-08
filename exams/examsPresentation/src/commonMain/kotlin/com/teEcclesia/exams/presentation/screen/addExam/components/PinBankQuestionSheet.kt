package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.exams.presentation.shared.mapper.toColor
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_topics
import teecclesia.designsystem.generated.resources.badge_pinned
import teecclesia.designsystem.generated.resources.failed_to_load_bank_questions
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.no_bank_questions_found
import teecclesia.designsystem.generated.resources.search_questions_hint
import teecclesia.designsystem.generated.resources.select_bank_question_title

@Composable
fun PinBankQuestionSheet(
    isVisible: Boolean,
    topics: List<QuestionTopic>,
    selectedTopicFilter: QuestionTopic?,
    searchQuery: String,
    questions: List<AdminBankQuestionSummary>,
    pinnedQuestionIds: Set<Long>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectTopicFilter: (QuestionTopic?) -> Unit,
    onSelectQuestion: (AdminBankQuestionSummary) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        horizontalPadding = 0.dp
    ) {
        PinBankQuestionSheetContent(
            topics = topics,
            selectedTopicFilter = selectedTopicFilter,
            searchQuery = searchQuery,
            questions = questions,
            pinnedQuestionIds = pinnedQuestionIds,
            isLoading = isLoading,
            isError = isError,
            isLoadingMore = isLoadingMore,
            onSearchQueryChange = onSearchQueryChange,
            onSelectTopicFilter = onSelectTopicFilter,
            onSelectQuestion = onSelectQuestion,
            onLoadMore = onLoadMore,
            onRetry = onRetry
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PinBankQuestionSheetContent(
    topics: List<QuestionTopic>,
    selectedTopicFilter: QuestionTopic?,
    searchQuery: String,
    questions: List<AdminBankQuestionSummary>,
    pinnedQuestionIds: Set<Long>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectTopicFilter: (QuestionTopic?) -> Unit,
    onSelectQuestion: (AdminBankQuestionSummary) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = questions,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.select_bank_question_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        CustomTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            labelText = stringResource(Res.string.search_questions_hint),
            leadingIcon = painterResource(Res.drawable.ic_search),
            trailingIcon = if (searchQuery.isNotEmpty()) painterResource(Res.drawable.ic_close) else null,
            onTrailingIconClick = if (searchQuery.isNotEmpty()) {
                { onSearchQueryChange("") }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        if (topics.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTopicFilter == null,
                    onClick = { onSelectTopicFilter(null) },
                    label = {
                        Text(
                            text = stringResource(Res.string.all_topics),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    }
                )
                topics.forEach { topic ->
                    FilterChip(
                        selected = selectedTopicFilter?.id == topic.id,
                        onClick = { onSelectTopicFilter(topic) },
                        label = {
                            Text(
                                text = topic.name,
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }
        }

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = questions.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_load_bank_questions),
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            if (questions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_bank_questions_found),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = questions,
                        key = { it.id }
                    ) { question ->
                        val isPinned = question.id in pinnedQuestionIds
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isPinned) {
                                        Theme.colorScheme.surfaceVariant
                                    } else {
                                        Theme.colorScheme.surface
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (isPinned) {
                                        Theme.colorScheme.primary
                                    } else {
                                        Theme.colorScheme.outlineVariant
                                    },
                                    RoundedCornerShape(10.dp)
                                )
                                .clickableNoRipple { onSelectQuestion(question) }
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ExamTagBadge(
                                    text = stringResource(question.questionType.toLabelResource()),
                                    color = Theme.colorScheme.primary
                                )
                                ExamTagBadge(
                                    text = stringResource(question.difficulty.toLabelResource()),
                                    color = question.difficulty.toColor(Theme.colorScheme)
                                )
                                if (isPinned) {
                                    ExamTagBadge(
                                        text = stringResource(Res.string.badge_pinned),
                                        color = Theme.colorScheme.secondary
                                    )
                                }
                            }
                            Text(
                                text = question.questionText,
                                style = Theme.typography.bodyMedium,
                                color = Theme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isLoadingMore) {
                        item(key = "loading_more_pin") {
                            ExamsLoadingMoreItem()
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PinBankQuestionSheetPreview() {
    Theme {
        PinBankQuestionSheetContent(
            topics = listOf(QuestionTopic(id = 1L, levelId = 1L, name = "طقس", lessons = emptyList())),
            selectedTopicFilter = null,
            searchQuery = "",
            questions = emptyList(),
            pinnedQuestionIds = emptySet(),
            isLoading = false,
            isError = false,
            isLoadingMore = false,
            onSearchQueryChange = {},
            onSelectTopicFilter = {},
            onSelectQuestion = {},
            onLoadMore = {},
            onRetry = {}
        )
    }
}
