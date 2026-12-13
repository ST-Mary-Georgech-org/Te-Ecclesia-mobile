package com.teEcclesia.exams.presentation.screen.myExams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.ExamBlockReason
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.StudentExamBlockInfo
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.domain.model.StudentResultStatus
import com.teEcclesia.exams.presentation.screen.adminExamLevels.ExamsRoleTab
import com.teEcclesia.exams.presentation.screen.adminExamLevels.toLabelResource
import com.teEcclesia.exams.presentation.screen.myExams.components.PendingExamSubmissionBanner
import com.teEcclesia.exams.presentation.screen.myExams.components.StudentExamResultSummarySection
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
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.teEcclesia.materials.api.MaterialsFeatureApi
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_duration_badge
import teecclesia.designsystem.generated.resources.exam_type_direct_grade
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.no_exams_found
import teecclesia.designsystem.generated.resources.question_points_badge
import teecclesia.designsystem.generated.resources.study_tab_title
import teecclesia.designsystem.generated.resources.take_exam

@Composable
fun MyExamsScreen(
    viewModel: MyExamsViewModel = koinViewModel(),
    materialsFeatureApi: MaterialsFeatureApi = koinInject()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MyExamsContent(
        state = state,
        listener = viewModel,
        materialsTabContent = {
            materialsFeatureApi.MyMaterialsTabContent(modifier = Modifier.weight(1f))
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyExamsContent(
    state: MyExamsUiState,
    listener: MyExamsInteractionListener,
    materialsTabContent: @Composable ColumnScope.() -> Unit
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.exams,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreExams
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.study_tab_title)
        )

        if (state.showRoleSwitcher) {
            AppSegmentedControl(
                options = ExamsRoleTab.entries,
                selectedOption = ExamsRoleTab.MY_EXAMS,
                onOptionSelected = listener::onSelectRoleTab,
                getName = ExamsRoleTab::toLabelResource,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (state.showMaterialsTab && state.showExamsTab) {
            AppSegmentedControl(
                options = StudyTab.entries,
                selectedOption = state.selectedStudyTab,
                onOptionSelected = listener::onSelectStudyTab,
                getName = StudyTab::toLabelResource,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        if (state.selectedStudyTab == StudyTab.MATERIALS && state.showMaterialsTab) {
            materialsTabContent()
        } else {
            PullToRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = listener::onReload,
                modifier = Modifier.weight(1f)
            ) {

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
                state.exams.isEmpty() && state.pendingDrafts.isEmpty() -> {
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
                            items = state.pendingDrafts,
                            key = { "pending_${it.exam.attemptId}" }
                        ) { draft ->
                            PendingExamSubmissionBanner(
                                examTitle = draft.exam.title,
                                isRetrying = draft.exam.attemptId in state.retryingAttemptIds,
                                onRetryClick = { listener.onRetryPendingSubmission(draft) }
                            )
                        }
                        items(
                            items = state.exams,
                            key = { it.id }
                        ) { exam ->
                            ExamSummaryCard(
                                title = exam.title,
                                description = exam.description,
                                startAt = exam.startAt,
                                endAt = exam.attemptEffectiveEndAt ?: exam.endAt,
                                statusText = stringResource(exam.status.toLabelResource()),
                                statusColor = exam.status.toBadgeColor(Theme.colorScheme),
                                metadataContent = {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ExamTagBadge(
                                            text = stringResource(
                                                Res.string.question_points_badge,
                                                exam.totalScore.formatScore()
                                            ),
                                            color = Theme.colorScheme.primary
                                        )
                                        if (exam.examType == ExamType.DIRECT_GRADE) {
                                            ExamTagBadge(
                                                text = stringResource(Res.string.exam_type_direct_grade),
                                                color = Theme.colorScheme.tertiary
                                            )
                                        }
                                        exam.durationMinutes?.let { minutes ->
                                            ExamTagBadge(
                                                text = stringResource(Res.string.exam_duration_badge, minutes),
                                                color = Theme.colorScheme.secondary
                                            )
                                        }
                                    }
                                },
                                actionContent = when {
                                    exam.isResumableOrActive() -> {
                                        {
                                            AppButton(
                                                type = AppButtonType.Primary,
                                                text = stringResource(Res.string.take_exam),
                                                onClick = { listener.onClickTakeExam(exam) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    exam.status == StudentExamStatus.BLOCKED -> {
                                        {
                                            Text(
                                                text = exam.blockInfo.toBlockReasonText(),
                                                style = Theme.typography.bodySmall,
                                                color = Theme.colorScheme.onErrorContainer,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Theme.colorScheme.errorContainer)
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                    exam.resultsPublished -> {
                                        {
                                            StudentExamResultSummarySection(
                                                exam = exam,
                                                onClickViewResult = { listener.onClickViewResult(exam) }
                                            )
                                        }
                                    }
                                    else -> null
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
}

@Preview
@Composable
private fun MyExamsScreenEmptyPreview() {
    Theme {
        MyExamsContent(
            state = MyExamsUiState(),
            listener = object : MyExamsInteractionListener {
                override fun onSelectStudyTab(tab: StudyTab) = Unit
                override fun onClickTakeExam(exam: StudentExamSummary) = Unit
                override fun onClickViewResult(exam: StudentExamSummary) = Unit
                override fun onSelectRoleTab(tab: ExamsRoleTab) = Unit
                override fun onRetryPendingSubmission(draft: LocalExamDraft) = Unit
                override fun onReload() = Unit
                override fun onLoadMoreExams() = Unit
            },
            materialsTabContent = {}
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
                        questionCount = 1,
                        blockInfo = null,
                        examType = ExamType.ONLINE,
                        resultsPublished = false,
                        resultStatus = null,
                        earnedScore = null,
                        maxPossibleScore = null,
                        passingScore = null,
                        passed = null,
                        graderNotes = null,
                        canViewDetailedReview = false,
                        durationMinutes = 45,
                        attemptEffectiveEndAt = null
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
                        status = StudentExamStatus.BLOCKED,
                        questionCount = 1,
                        blockInfo = StudentExamBlockInfo(
                            reason = ExamBlockReason.ATTENDANCE,
                            requiredAttendancePercentage = 75,
                            actualAttendancePercentage = 50,
                            attendedEventsCount = 2,
                            requiredEventsCount = 4
                        ),
                        examType = ExamType.ONLINE,
                        resultsPublished = false,
                        resultStatus = null,
                        earnedScore = null,
                        maxPossibleScore = null,
                        passingScore = null,
                        passed = null,
                        graderNotes = null,
                        canViewDetailedReview = false,
                        durationMinutes = null,
                        attemptEffectiveEndAt = null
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
                        questionCount = 1,
                        blockInfo = null,
                        examType = ExamType.ONLINE,
                        resultsPublished = true,
                        resultStatus = StudentResultStatus.PUBLISHED,
                        earnedScore = 18.0,
                        maxPossibleScore = 20.0,
                        passingScore = 10.0,
                        passed = true,
                        graderNotes = "Excellent work!",
                        canViewDetailedReview = true,
                        durationMinutes = null,
                        attemptEffectiveEndAt = null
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
                        questionCount = 0,
                        blockInfo = null,
                        examType = ExamType.DIRECT_GRADE,
                        resultsPublished = true,
                        resultStatus = StudentResultStatus.ABSENT,
                        earnedScore = null,
                        maxPossibleScore = 20.0,
                        passingScore = 10.0,
                        passed = null,
                        graderNotes = null,
                        canViewDetailedReview = false,
                        durationMinutes = null,
                        attemptEffectiveEndAt = null
                    )
                )
            ),
            listener = object : MyExamsInteractionListener {
                override fun onSelectStudyTab(tab: StudyTab) = Unit
                override fun onClickTakeExam(exam: StudentExamSummary) = Unit
                override fun onClickViewResult(exam: StudentExamSummary) = Unit
                override fun onSelectRoleTab(tab: ExamsRoleTab) = Unit
                override fun onRetryPendingSubmission(draft: LocalExamDraft) = Unit
                override fun onReload() = Unit
                override fun onLoadMoreExams() = Unit
            },
            materialsTabContent = {}
        )
    }
}
