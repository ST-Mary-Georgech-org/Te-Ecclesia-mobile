package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.components.DirectGradePreviewCard
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.components.EditDirectGradeSheet
import com.teEcclesia.exams.presentation.shared.components.ExamSummaryCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.approve_and_save_grades
import teecclesia.designsystem.generated.resources.download_direct_grades_template
import teecclesia.designsystem.generated.resources.excel_upload_instructions
import teecclesia.designsystem.generated.resources.exclude_invalid_rows
import teecclesia.designsystem.generated.resources.fix_or_remove_invalid_rows
import teecclesia.designsystem.generated.resources.import_direct_grades_title
import teecclesia.designsystem.generated.resources.invalid_rows_count
import teecclesia.designsystem.generated.resources.no_rows_to_import
import teecclesia.designsystem.generated.resources.overwrite_warnings_count
import teecclesia.designsystem.generated.resources.select_excel_file
import teecclesia.designsystem.generated.resources.selected_file_name
import teecclesia.designsystem.generated.resources.skipped_empty_rows_count
import teecclesia.designsystem.generated.resources.valid_rows_count

@Composable
fun AdminImportDirectGradesScreen(
    examId: Long,
    examTitle: String,
    maxScore: Double,
    viewModel: AdminImportDirectGradesViewModel = koinViewModel(
        parameters = { parametersOf(examId, examTitle, maxScore) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminImportDirectGradesContent(state = state, listener = viewModel)
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun AdminImportDirectGradesContent(
    state: AdminImportDirectGradesUiState,
    listener: AdminImportDirectGradesInteractionListener
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.import_direct_grades_title),
            subtitle = state.examTitle,
            onClickBack = listener::onClickBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "upload_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Theme.colorScheme.surface)
                        .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.excel_upload_instructions),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.download_direct_grades_template),
                            state = if (state.isDownloadingTemplate) AppButtonState.Loading else AppButtonState.Enabled,
                            onClick = listener::onClickDownloadTemplate,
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
            }

            if (state.isUploadingPreview) {
                items(4) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ExamSummaryCardShimmer()
                    }
                }
            } else if (state.preview != null) {
                item(key = "summary_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Theme.colorScheme.surface)
                                .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExamTagBadge(
                                text = stringResource(Res.string.valid_rows_count, state.validCount),
                                color = Theme.colorScheme.primary
                            )
                            ExamTagBadge(
                                text = stringResource(Res.string.invalid_rows_count, state.invalidCount),
                                color = if (state.invalidCount > 0) Theme.colorScheme.error else Theme.colorScheme.onSurfaceVariant
                            )
                            ExamTagBadge(
                                text = stringResource(Res.string.skipped_empty_rows_count, state.skippedEmptyRowsCount),
                                color = Theme.colorScheme.onSurfaceVariant
                            )
                            if (state.updatesExistingCount > 0) {
                                ExamTagBadge(
                                    text = stringResource(Res.string.overwrite_warnings_count, state.updatesExistingCount),
                                    color = Theme.colorScheme.tertiary
                                )
                            }
                        }

                        if (state.invalidCount > 0) {
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.exclude_invalid_rows),
                                onClick = listener::onClickExcludeInvalidRows,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                stickyHeader(key = "filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Theme.colorScheme.background)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ImportDirectGradeFilter.entries.forEach { filter ->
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
                }

                if (state.filteredItems.isEmpty()) {
                    item(key = "empty_state") {
                        ExamsEmptyState(
                            message = stringResource(Res.string.no_rows_to_import),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 48.dp),
                            scrollable = false
                        )
                    }
                } else {
                    val duplicateCodes = state.duplicateCodes
                    itemsIndexed(
                        items = state.filteredItems,
                        key = { index, item -> "${item.rowNumber}_${item.studentCode}_$index" }
                    ) { _, item ->
                        val isDup = item.studentCode.trim().uppercase() in duplicateCodes
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            DirectGradePreviewCard(
                                item = item,
                                maxScore = state.maxScore,
                                isDuplicateCode = isDup,
                                isValid = state.isRowValid(item),
                                onClickEdit = { listener.onClickEditItem(item) },
                                onClickRemove = { listener.onClickRemoveItem(item) }
                            )
                        }
                    }
                }
            }
        }

        if (!state.isUploadingPreview && state.preview != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Theme.colorScheme.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.invalidCount > 0) {
                    Text(
                        text = stringResource(Res.string.fix_or_remove_invalid_rows, state.invalidCount),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.error
                    )
                } else if (state.items.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.no_rows_to_import),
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
        }
    }

    EditDirectGradeSheet(
        draft = state.editingDraft,
        maxScore = state.maxScore,
        listener = listener
    )
}

@Preview
@Composable
private fun AdminImportDirectGradesScreenPreview() {
    Theme {
        AdminImportDirectGradesContent(
            state = AdminImportDirectGradesUiState(
                examId = 1L,
                examTitle = "امتحان الألحان",
                maxScore = 20.0
            ),
            listener = object : AdminImportDirectGradesInteractionListener {
                override fun onClickBack() = Unit
                override fun onClickDownloadTemplate() = Unit
                override fun onClickSelectExcelFile() = Unit
                override fun onSelectFilter(filter: ImportDirectGradeFilter) = Unit
                override fun onClickEditItem(item: ParsedDirectGradeImportItem) = Unit
                override fun onClickRemoveItem(item: ParsedDirectGradeImportItem) = Unit
                override fun onClickExcludeInvalidRows() = Unit
                override fun onClickSaveGrades() = Unit
                override fun onDismissEditSheet() = Unit
                override fun onSaveEditSheet() = Unit
                override fun onEditDraftScoreChange(value: String) = Unit
                override fun onEditDraftAbsentToggle(absent: Boolean) = Unit
                override fun onEditDraftNotesChange(value: String) = Unit
            }
        )
    }
}
