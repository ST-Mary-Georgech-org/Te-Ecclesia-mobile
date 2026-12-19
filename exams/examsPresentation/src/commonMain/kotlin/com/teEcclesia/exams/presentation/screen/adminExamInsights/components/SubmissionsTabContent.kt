package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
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
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.archived_count_badge
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.manual_grading_excel_action
import teecclesia.designsystem.generated.resources.no_submissions_found
import teecclesia.designsystem.generated.resources.pending_review_count_badge
import teecclesia.designsystem.generated.resources.submissions_count_badge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmissionsTabContent(
    submissions: List<AdminSubmissionSummary>,
    totalSubmissions: Long,
    pendingReviewCount: Long,
    archivedCount: Long,
    selectedFilter: AdminSubmissionFilterStatus,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    onSelectFilter: (AdminSubmissionFilterStatus) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onClickSubmission: (AdminSubmissionSummary) -> Unit,
    onClickManualGradingExcel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = submissions,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(modifier = modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(Res.string.submissions_count_badge, totalSubmissions),
                color = Theme.colorScheme.primary
            )
            ExamTagBadge(
                text = stringResource(Res.string.pending_review_count_badge, pendingReviewCount),
                color = if (pendingReviewCount > 0L) {
                    Theme.colorScheme.tertiary
                } else {
                    Theme.colorScheme.secondary
                }
            )
            ExamTagBadge(
                text = stringResource(Res.string.archived_count_badge, archivedCount),
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        AppButton(
            type = AppButtonType.Secondary,
            size = AppButtonSize.Small,
            text = stringResource(Res.string.manual_grading_excel_action),
            onClick = onClickManualGradingExcel,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminSubmissionFilterStatus.entries.forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectFilter(filter) },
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
            isLoading -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(5) { ExamSummaryCardShimmer() }
                }
            }

            isError && submissions.isEmpty() -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_submissions),
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            submissions.isEmpty() -> {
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
                        items = submissions,
                        key = { it.attemptId }
                    ) { submission ->
                        SubmissionSummaryCard(
                            submission = submission,
                            onClick = { onClickSubmission(submission) }
                        )
                    }

                    if (isLoadingMore) {
                        item(key = "loading_more_submissions") {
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
private fun SubmissionsTabContentPreview() {
    Theme {
        SubmissionsTabContent(
            submissions = emptyList(),
            totalSubmissions = 12L,
            pendingReviewCount = 3L,
            archivedCount = 1L,
            selectedFilter = AdminSubmissionFilterStatus.ALL,
            isLoading = false,
            isLoadingMore = false,
            isError = false,
            onSelectFilter = {},
            onLoadMore = {},
            onRetry = {},
            onClickSubmission = {},
            onClickManualGradingExcel = {}
        )
    }
}
