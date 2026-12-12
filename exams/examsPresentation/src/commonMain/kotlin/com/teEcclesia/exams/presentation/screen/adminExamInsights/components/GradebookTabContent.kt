package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.presentation.screen.adminExamInsights.PendingDirectGradeEdit
import com.teEcclesia.exams.presentation.screen.adminExamInsights.toLabelResource
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_roles
import teecclesia.designsystem.generated.resources.all_years
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.failed_to_load_gradebook
import teecclesia.designsystem.generated.resources.import_direct_grades_title
import teecclesia.designsystem.generated.resources.no_gradebook_students_found
import teecclesia.designsystem.generated.resources.save_batch_direct_grades
import teecclesia.designsystem.generated.resources.search_students_hint

@Composable
fun GradebookTabContent(
    students: List<GradebookStudent>,
    searchQuery: String,
    selectedStatusFilter: GradebookStudentStatus?,
    selectedYearFilter: LookupResponse?,
    selectedSort: GradebookSortOption,
    pendingDirectGrades: Map<String, PendingDirectGradeEdit>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    isSavingBatch: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectStatusFilter: (GradebookStudentStatus?) -> Unit,
    onClickYearFilter: () -> Unit,
    onClickSort: () -> Unit,
    onClickImportDirectGrades: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onClickStudent: (GradebookStudent) -> Unit,
    onSaveBatchDirectGrades: () -> Unit,
    onDiscardBatchDirectGrades: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = students,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(modifier = modifier.fillMaxSize()) {
        CustomTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            labelText = stringResource(Res.string.search_students_hint),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedStatusFilter == null,
                onClick = { onSelectStatusFilter(null) },
                label = {
                    Text(
                        text = stringResource(Res.string.all_roles),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onBackground
                    )
                }
            )
            GradebookStudentStatus.entries.forEach { status ->
                FilterChip(
                    selected = selectedStatusFilter == status,
                    onClick = { onSelectStatusFilter(status) },
                    label = {
                        Text(
                            text = stringResource(status.toLabelResource()),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = selectedYearFilter?.name ?: stringResource(Res.string.all_years),
                onClick = onClickYearFilter,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(selectedSort.toLabelResource()),
                onClick = onClickSort,
                modifier = Modifier.weight(1f)
            )
        }

        AppButton(
            type = AppButtonType.Secondary,
            size = AppButtonSize.Small,
            text = stringResource(Res.string.import_direct_grades_title),
            onClick = onClickImportDirectGrades,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        )

        when {
            isLoading -> {
                ExamInsightsShimmer(modifier = Modifier.weight(1f))
            }

            isError -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_gradebook),
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            students.isEmpty() -> {
                ExamsEmptyState(
                    message = stringResource(Res.string.no_gradebook_students_found),
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = students, key = { it.studentId }) { student ->
                        GradebookStudentCard(
                            student = student,
                            pendingEdit = pendingDirectGrades[student.studentId],
                            onClick = { onClickStudent(student) }
                        )
                    }

                    if (isLoadingMore) {
                        item(key = "gradebook_loading_more") {
                            ExamsLoadingMoreItem()
                        }
                    }
                }
            }
        }

        if (pendingDirectGrades.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Theme.colorScheme.surface)
                    .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.cancel),
                    onClick = onDiscardBatchDirectGrades,
                    state = if (isSavingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.save_batch_direct_grades, pendingDirectGrades.size),
                    onClick = onSaveBatchDirectGrades,
                    state = if (isSavingBatch) AppButtonState.Loading else AppButtonState.Enabled,
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}

@Preview
@Composable
private fun GradebookTabContentPreview() {
    Theme {
        GradebookTabContent(
            students = listOf(
                GradebookStudent(
                    studentId = "1",
                    studentName = "كيرلس مجدي",
                    studentCode = "DS-204",
                    deaconsYearName = "السنة الثانية",
                    status = GradebookStudentStatus.NOT_SUBMITTED,
                    attemptId = null,
                    entrySource = null,
                    score = null,
                    maxScore = 20.0,
                    percentage = null,
                    passed = null,
                    graderNotes = null,
                    submittedAt = null,
                    gradedAt = null,
                    gradedByName = null,
                    examResourceUrl = null,
                    resourceLinkOpenedAt = null,
                    resourceLinkCopiedAt = null
                )
            ),
            searchQuery = "",
            selectedStatusFilter = null,
            selectedYearFilter = null,
            selectedSort = GradebookSortOption.NAME_ASC,
            pendingDirectGrades = emptyMap(),
            isLoading = false,
            isLoadingMore = false,
            isError = false,
            isSavingBatch = false,
            onSearchQueryChange = {},
            onSelectStatusFilter = {},
            onClickYearFilter = {},
            onClickSort = {},
            onClickImportDirectGrades = {},
            onLoadMore = {},
            onRetry = {},
            onClickStudent = {},
            onSaveBatchDirectGrades = {},
            onDiscardBatchDirectGrades = {}
        )
    }
}
