package com.teEcclesia.exams.presentation.screen.adminExamSubmissions

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.presentation.screen.adminExamSubmissions.components.SubmissionSummaryCard
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.archived_count_badge
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.no_submissions_found
import teecclesia.designsystem.generated.resources.pending_review_count_badge
import teecclesia.designsystem.generated.resources.submissions_count_badge
import teecclesia.designsystem.generated.resources.submissions_title

@Composable
fun AdminExamSubmissionsScreen(
    examId: Long,
    examTitle: String,
    viewModel: AdminExamSubmissionsViewModel = koinViewModel(
        parameters = { parametersOf(examId, examTitle) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminExamSubmissionsContent(state = state, listener = viewModel)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminExamSubmissionsContent(
    state: AdminExamSubmissionsUiState,
    listener: AdminExamSubmissionsInteractionListener
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.submissions,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMore
    )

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
                title = state.examTitle,
                subtitle = stringResource(Res.string.submissions_title),
                onClickBack = listener::onClickBack
            )

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExamTagBadge(
                    text = stringResource(Res.string.submissions_count_badge, state.totalSubmissions),
                    color = Theme.colorScheme.primary
                )
                ExamTagBadge(
                    text = stringResource(
                        Res.string.pending_review_count_badge,
                        state.pendingReviewCount
                    ),
                    color = if (state.pendingReviewCount > 0L) {
                        Theme.colorScheme.tertiary
                    } else {
                        Theme.colorScheme.secondary
                    }
                )
                ExamTagBadge(
                    text = stringResource(
                        Res.string.archived_count_badge,
                        state.archivedCount
                    ),
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminSubmissionFilterStatus.entries.forEach { filter ->
                    val isSelected = state.selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { listener.onSelectFilter(filter) },
                        label = {
                            Text(
                                text = stringResource(filter.toLabelResource()),
                                style = Theme.typography.labelLarge,
                                color = if (isSelected) {
                                    Theme.colorScheme.onSecondaryContainer
                                } else {
                                    Theme.colorScheme.onSurface
                                }
                            )
                        }
                    )
                }
            }

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) { ExamSummaryCardShimmer() }
                    }
                }

                state.isError && state.submissions.isEmpty() -> {
                    ExamsErrorState(
                        message = stringResource(Res.string.failed_to_load_submissions),
                        onRetry = listener::onReload,
                        modifier = Modifier.weight(1f)
                    )
                }

                state.submissions.isEmpty() -> {
                    ExamsEmptyState(
                        message = stringResource(Res.string.no_submissions_found),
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
                        items(
                            items = state.submissions,
                            key = { it.attemptId }
                        ) { submission ->
                            SubmissionSummaryCard(
                                submission = submission,
                                onClick = { listener.onClickSubmission(submission) }
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "loading_more_submissions") {
                                ExamsLoadingMoreItem()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AdminExamSubmissionsScreenPreview() {
    Theme {
        AdminExamSubmissionsContent(
            state = AdminExamSubmissionsUiState(
                examId = 1L,
                examTitle = "امتحان الطقس",
                totalSubmissions = 12L,
                pendingReviewCount = 3L,
                isLoading = false
            ),
            listener = object : AdminExamSubmissionsInteractionListener {
                override fun onClickBack() = Unit
                override fun onSelectFilter(filter: AdminSubmissionFilterStatus) = Unit
                override fun onClickSubmission(submission: AdminSubmissionSummary) = Unit
                override fun onReload() = Unit
                override fun onLoadMore() = Unit
            }
        )
    }
}
