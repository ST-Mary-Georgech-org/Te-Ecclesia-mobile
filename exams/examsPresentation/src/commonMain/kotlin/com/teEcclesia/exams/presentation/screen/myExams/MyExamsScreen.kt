package com.teEcclesia.exams.presentation.screen.myExams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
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
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCard
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.my_exams
import teecclesia.designsystem.generated.resources.no_exams_found
import teecclesia.designsystem.generated.resources.question_points_badge
import teecclesia.designsystem.generated.resources.take_exam

@Composable
fun MyExamsScreen(
    viewModel: MyExamsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MyExamsContent(state = state, listener = viewModel)
}

@Composable
private fun MyExamsContent(
    state: MyExamsUiState,
    listener: MyExamsInteractionListener
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.exams,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreExams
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
                title = stringResource(Res.string.my_exams)
            )

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) {
                            ExamSummaryCardShimmer()
                        }
                    }
                }
                state.isError && state.exams.isEmpty() -> {
                    ExamsErrorState(
                        message = stringResource(Res.string.failed_to_load_exams),
                        onRetry = listener::onReload
                    )
                }
                state.exams.isEmpty() -> {
                    ExamsEmptyState(
                        message = stringResource(Res.string.no_exams_found)
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.exams,
                            key = { it.id }
                        ) { exam ->
                            ExamSummaryCard(
                                title = exam.title,
                                description = exam.description,
                                startAt = exam.startAt,
                                endAt = exam.endAt,
                                statusText = stringResource(exam.status.toLabelResource()),
                                statusColor = exam.status.toBadgeColor(Theme.colorScheme),
                                metadataContent = {
                                    ExamTagBadge(
                                        text = stringResource(
                                            Res.string.question_points_badge,
                                            exam.totalScore.formatScore()
                                        ),
                                        color = Theme.colorScheme.primary
                                    )
                                },
                                actionContent = if (exam.status == StudentExamStatus.ACTIVE) {
                                    {
                                        AppButton(
                                            type = AppButtonType.Primary,
                                            text = stringResource(Res.string.take_exam),
                                            onClick = { listener.onClickTakeExam(exam) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "loading_more") {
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
private fun MyExamsScreenEmptyPreview() {
    Theme {
        MyExamsContent(
            state = MyExamsUiState(),
            listener = object : MyExamsInteractionListener {
                override fun onClickTakeExam(exam: StudentExamSummary) = Unit
                override fun onReload() = Unit
                override fun onLoadMoreExams() = Unit
            }
        )
    }
}

@Preview
@Composable
private fun MyExamsScreenWithDataPreview() {
    Theme {
        MyExamsContent(
            state = MyExamsUiState(
                exams = listOf(
                    StudentExamSummary(
                        id = 1L,
                        title = "Math Exam",
                        description = "This is a math exam.",
                        totalScore = 20.0,
                        startAt = LocalDateTime(
                            date = LocalDate(2024, 6, 1),
                            time = LocalTime(9, 0)
                        ),
                        endAt = LocalDateTime(
                            date = LocalDate(2024, 6, 1),
                            time = LocalTime(11, 0)
                        ),
                        status = StudentExamStatus.ACTIVE,
                        questionCount = 1
                    ),
                    StudentExamSummary(
                        id = 2L,
                        title = "Science Exam",
                        description = "This is a science exam.",
                        totalScore = 20.0,
                        startAt = LocalDateTime(
                            date = LocalDate(2024, 6, 2),
                            time = LocalTime(10, 0)
                        ),
                        endAt = LocalDateTime(
                            date = LocalDate(2024, 6, 2),
                            time = LocalTime(12, 0)
                        ),
                        status = StudentExamStatus.UPCOMING,
                        questionCount = 1
                    ),
                    StudentExamSummary(
                        id = 3L,
                        title = "History Exam",
                        description = "This is a history exam.",
                        totalScore = 20.0,
                        startAt = LocalDateTime(
                            date = LocalDate(2024, 5, 30),
                            time = LocalTime(14, 0)
                        ),
                        endAt = LocalDateTime(
                            date = LocalDate(2024, 5, 30),
                            time = LocalTime(16, 0)
                        ),
                        status = StudentExamStatus.SUBMITTED,
                        questionCount = 1
                    ),
                    StudentExamSummary(
                        id = 4L,
                        title = "Geography Exam",
                        description = "This is a geography exam.",
                        totalScore = 20.0,
                        startAt = LocalDateTime(
                            date = LocalDate(2024, 5, 28),
                            time = LocalTime(13, 0)
                        ),
                        endAt = LocalDateTime(
                            date = LocalDate(2024, 5, 28),
                            time = LocalTime(15, 0)
                        ),
                        status = StudentExamStatus.MISSED,
                        questionCount = 1
                    )
                )
            ),
            listener = object : MyExamsInteractionListener {
                override fun onClickTakeExam(exam: StudentExamSummary) = Unit
                override fun onReload() = Unit
                override fun onLoadMoreExams() = Unit
            }
        )
    }
}
