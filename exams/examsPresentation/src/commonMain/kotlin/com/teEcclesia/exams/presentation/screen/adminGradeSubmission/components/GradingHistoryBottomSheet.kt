package com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.AdminGradingLog
import com.teEcclesia.exams.domain.model.AdminGradingLogItem
import com.teEcclesia.exams.domain.model.GradingActionType
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.toBadgeColor
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_grading_history
import teecclesia.designsystem.generated.resources.grading_history_max_score_change
import teecclesia.designsystem.generated.resources.grading_history_question_change
import teecclesia.designsystem.generated.resources.grading_history_score_change
import teecclesia.designsystem.generated.resources.grading_history_title
import teecclesia.designsystem.generated.resources.no_grading_history
import teecclesia.designsystem.generated.resources.system_grader_name

@Composable
fun GradingHistoryBottomSheet(
    isVisible: Boolean,
    logs: List<AdminGradingLog>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        GradingHistoryBottomSheetContent(
            logs = logs,
            isLoading = isLoading,
            isLoadingMore = isLoadingMore,
            isError = isError,
            onRetry = onRetry,
            onLoadMore = onLoadMore
        )
    }
}

@Composable
fun GradingHistoryBottomSheetContent(
    logs: List<AdminGradingLog>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = logs,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.grading_history_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError && logs.isEmpty(),
            isEmpty = logs.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_load_grading_history),
            onRetry = onRetry
        ) {
            if (logs.isEmpty()) {
                ExamsEmptyState(
                    message = stringResource(Res.string.no_grading_history),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = logs,
                        key = { it.id }
                    ) { log ->
                        GradingHistoryLogCard(log = log)
                    }

                    if (isLoadingMore) {
                        item(key = "loading_more_grading_history") {
                            ExamsLoadingMoreItem()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradingHistoryLogCard(
    log: AdminGradingLog
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ExamTagBadge(
                text = stringResource(log.actionType.toLabelResource()),
                color = log.actionType.toBadgeColor(Theme.colorScheme)
            )
            Text(
                text = log.createdAt.format(),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = log.actorName ?: stringResource(Res.string.system_grader_name),
            style = Theme.typography.titleSmall,
            color = Theme.colorScheme.onBackground
        )

        val prevMax = log.previousMaxScore
        val newMax = log.newMaxScore
        if (prevMax != null && newMax != null && prevMax != newMax) {
            Text(
                text = stringResource(
                    Res.string.grading_history_max_score_change,
                    prevMax.formatScore(),
                    newMax.formatScore()
                ),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.tertiary
            )
        }

        val prevTotal = log.previousTotalScore
        val newTotal = log.newTotalScore
        if (newTotal != null && prevTotal != newTotal) {
            Text(
                text = stringResource(
                    Res.string.grading_history_score_change,
                    prevTotal?.formatScore() ?: "-",
                    newTotal.formatScore()
                ),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.primary
            )
        }

        if (log.items.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Theme.colorScheme.surfaceVariant)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                log.items.forEach { item ->
                    GradingHistoryItemRow(item = item)
                }
            }
        }
    }
}

@Composable
private fun GradingHistoryItemRow(
    item: AdminGradingLogItem
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(
                Res.string.grading_history_question_change,
                item.questionOrder,
                item.previousPoints?.formatScore() ?: "-",
                item.newPoints?.formatScore() ?: "-"
            ),
            style = Theme.typography.bodySmall,
            color = Theme.colorScheme.onBackground
        )
        val feedback = item.newFeedback
        if (!feedback.isNullOrBlank()) {
            Text(
                text = feedback,
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun GradingHistoryBottomSheetPreview() {
    Theme {
        GradingHistoryBottomSheetContent(
            logs = listOf(
                AdminGradingLog(
                    id = 2L,
                    actionType = GradingActionType.MANUAL_GRADE,
                    actorName = "أ. مينا يوسف",
                    previousMaxScore = 20.0,
                    newMaxScore = 20.0,
                    previousTotalScore = 12.0,
                    newTotalScore = 17.5,
                    createdAt = LocalDateTime(LocalDate(2026, 11, 25), LocalTime(19, 45)),
                    items = listOf(
                        AdminGradingLogItem(
                            id = 1L,
                            answerId = 10L,
                            questionOrder = 3,
                            previousPoints = null,
                            newPoints = 5.5,
                            previousFeedback = null,
                            newFeedback = "إجابة ممتازة"
                        )
                    )
                ),
                AdminGradingLog(
                    id = 1L,
                    actionType = GradingActionType.AUTO_GRADED,
                    actorName = null,
                    previousMaxScore = null,
                    newMaxScore = 20.0,
                    previousTotalScore = null,
                    newTotalScore = 12.0,
                    createdAt = LocalDateTime(LocalDate(2026, 11, 25), LocalTime(18, 0)),
                    items = emptyList()
                )
            ),
            isLoading = false,
            isLoadingMore = false,
            isError = false,
            onRetry = {},
            onLoadMore = {}
        )
    }
}
