package com.teEcclesia.exams.presentation.screen.adminImportManualGrades

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ManualGradingExportScope
import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.toStringResource
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.components.EditManualGradeSheet
import com.teEcclesia.exams.presentation.screen.adminImportManualGrades.components.ManualGradePreviewCard
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.approve_and_save_grades
import teecclesia.designsystem.generated.resources.exclude_invalid_rows
import teecclesia.designsystem.generated.resources.export_manual_grading_sheet
import teecclesia.designsystem.generated.resources.fix_or_remove_invalid_rows
import teecclesia.designsystem.generated.resources.invalid_rows_count
import teecclesia.designsystem.generated.resources.manual_grading_excel_instructions
import teecclesia.designsystem.generated.resources.manual_grading_excel_title
import teecclesia.designsystem.generated.resources.manual_grading_unchanged_rows_count
import teecclesia.designsystem.generated.resources.no_rows_to_import
import teecclesia.designsystem.generated.resources.overwrite_warnings_count
import teecclesia.designsystem.generated.resources.select_excel_file
import teecclesia.designsystem.generated.resources.selected_file_name
import teecclesia.designsystem.generated.resources.skipped_empty_rows_count
import teecclesia.designsystem.generated.resources.valid_rows_count

@Composable
fun AdminImportManualGradesScreen(
    examId: Long,
    examTitle: String,
    viewModel: AdminImportManualGradesViewModel = koinViewModel(
        parameters = { parametersOf(examId, examTitle) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminImportManualGradesContent(state = state, listener = viewModel)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminImportManualGradesContent(
    state: AdminImportManualGradesUiState,
    listener: AdminImportManualGradesInteractionListener
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.manual_grading_excel_title),
            subtitle = state.examTitle,
            onClickBack = listener::onClickBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Theme.colorScheme.surface)
                .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(Res.string.manual_grading_excel_instructions),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ManualGradingExportScope.entries.forEach { scope ->
                    FilterChip(
                        selected = state.exportScope == scope,
                        onClick = { listener.onSelectExportScope(scope) },
                        label = {
                            Text(
                                text = stringResource(scope.toLabelResource()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.export_manual_grading_sheet),
                    state = if (state.isExportingSheet) AppButtonState.Loading else AppButtonState.Enabled,
                    onClick = listener::onClickExportSheet,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.select_excel_file),
                    state = if (state.isUploadingPreview) AppButtonState.Loading else AppButtonState.Enabled,
                    onClick = listener::onClickSelectExcelFile,
                    modifier = Modifier.weight(1f)
                )
            }

            state.selectedFileName?.let { fileName ->
                Text(
                    text = stringResource(Res.string.selected_file_name, fileName),
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }

            state.fileValidationError?.let { error ->
                Text(
                    text = stringResource(error.toStringResource()),
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.error
                )
            }
        }

        if (state.isUploadingPreview) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(4) { ExamSummaryCardShimmer() }
            }
        } else if (state.preview != null) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExamTagBadge(
                    text = stringResource(Res.string.valid_rows_count, state.validCount),
                    color = Theme.colorScheme.primary
                )
                if (state.invalidCount > 0) {
                    ExamTagBadge(
                        text = stringResource(Res.string.invalid_rows_count, state.invalidCount),
                        color = Theme.colorScheme.error
                    )
                }
                if (state.updatesExistingCount > 0) {
                    ExamTagBadge(
                        text = stringResource(Res.string.overwrite_warnings_count, state.updatesExistingCount),
                        color = Theme.colorScheme.tertiary
                    )
                }
                if (state.skippedEmptyRowsCount > 0) {
                    ExamTagBadge(
                        text = stringResource(Res.string.skipped_empty_rows_count, state.skippedEmptyRowsCount),
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.unchangedCount > 0) {
                    ExamTagBadge(
                        text = stringResource(Res.string.manual_grading_unchanged_rows_count, state.unchangedCount),
                        color = Theme.colorScheme.secondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ImportManualGradeFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = state.selectedFilter == filter,
                        onClick = { listener.onSelectFilter(filter) },
                        label = {
                            Text(
                                text = stringResource(filter.toLabelResource()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }

            if (state.invalidCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.exclude_invalid_rows, state.invalidCount),
                        onClick = listener::onClickExcludeInvalidRows,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (state.filteredItems.isEmpty()) {
                ExamsEmptyState(
                    message = stringResource(Res.string.no_rows_to_import),
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.filteredItems,
                        key = { it.rowNumber }
                    ) { item ->
                        val isDuplicate = item.answerId != null && item.answerId in state.duplicateAnswerIds
                        ManualGradePreviewCard(
                            item = item,
                            isDuplicateAnswerId = isDuplicate,
                            isValid = state.isRowValid(item),
                            onClickEdit = { listener.onClickEditItem(item) },
                            onClickRemove = { listener.onClickRemoveItem(item) }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Theme.colorScheme.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.invalidCount > 0) {
                    Text(
                        text = stringResource(Res.string.fix_or_remove_invalid_rows),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.error
                    )
                }
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Large,
                    text = stringResource(Res.string.approve_and_save_grades, state.validCount),
                    state = when {
                        state.isSavingGrades -> AppButtonState.Loading
                        state.canSave -> AppButtonState.Enabled
                        else -> AppButtonState.Disabled
                    },
                    onClick = listener::onClickSaveGrades,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }

    EditManualGradeSheet(
        draft = state.editingDraft,
        listener = listener
    )
}

@Preview
@Composable
private fun AdminImportManualGradesScreenPreview() {
    Theme {
        AdminImportManualGradesContent(
            state = AdminImportManualGradesUiState(
                examId = 1L,
                examTitle = "امتحان الألحان والطقس"
            ),
            listener = object : AdminImportManualGradesInteractionListener {
                override fun onClickBack() = Unit
                override fun onSelectExportScope(scope: ManualGradingExportScope) = Unit
                override fun onClickExportSheet() = Unit
                override fun onClickSelectExcelFile() = Unit
                override fun onSelectFilter(filter: ImportManualGradeFilter) = Unit
                override fun onClickEditItem(item: ParsedManualGradeImportItem) = Unit
                override fun onClickRemoveItem(item: ParsedManualGradeImportItem) = Unit
                override fun onClickExcludeInvalidRows() = Unit
                override fun onClickSaveGrades() = Unit
                override fun onDismissEditSheet() = Unit
                override fun onSaveEditSheet() = Unit
                override fun onEditDraftScoreChange(value: String) = Unit
            }
        )
    }
}
