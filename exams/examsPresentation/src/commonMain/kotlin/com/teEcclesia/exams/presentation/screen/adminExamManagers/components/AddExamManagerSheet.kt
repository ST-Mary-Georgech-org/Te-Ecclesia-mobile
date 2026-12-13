package com.teEcclesia.exams.presentation.screen.adminExamManagers.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_exam_manager
import teecclesia.designsystem.generated.resources.already_exam_manager_badge
import teecclesia.designsystem.generated.resources.failed_to_load_exam_managers
import teecclesia.designsystem.generated.resources.no_servants_found
import teecclesia.designsystem.generated.resources.retry
import teecclesia.designsystem.generated.resources.search_servants_hint

@Composable
fun AddExamManagerSheet(
    isVisible: Boolean,
    searchQuery: String,
    servants: List<ExamManager>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onSelectServant: (ExamManager) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        AddExamManagerSheetContent(
            searchQuery = searchQuery,
            servants = servants,
            isLoading = isLoading,
            isLoadingMore = isLoadingMore,
            isError = isError,
            onSearchQueryChange = onSearchQueryChange,
            onLoadMore = onLoadMore,
            onRetry = onRetry,
            onSelectServant = onSelectServant
        )
    }
}

@Composable
fun AddExamManagerSheetContent(
    searchQuery: String,
    servants: List<ExamManager>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onSelectServant: (ExamManager) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = servants,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.add_exam_manager),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        CustomTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            labelText = stringResource(Res.string.search_servants_hint),
            modifier = Modifier.fillMaxWidth()
        )

        when {
            isLoading -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) {
                        ExamManagerCardShimmer()
                    }
                }
            }

            isError -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.failed_to_load_exam_managers),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        text = stringResource(Res.string.retry),
                        onClick = onRetry
                    )
                }
            }

            servants.isEmpty() -> {
                Text(
                    text = stringResource(Res.string.no_servants_found),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = servants, key = { it.userId }) { servant ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Theme.colorScheme.surface)
                                .border(
                                    1.dp,
                                    Theme.colorScheme.outlineVariant,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectServant(servant) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = servant.fullName.ifBlank { servant.displayName },
                                    style = Theme.typography.titleSmall,
                                    color = Theme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = listOfNotNull(
                                    servant.code?.takeIf { it.isNotBlank() },
                                    servant.phone.takeIf { it.isNotBlank() }
                                ).joinToString(" • ")
                                if (subtitle.isNotBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = Theme.typography.bodySmall,
                                        color = Theme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (servant.canManageExams) {
                                ExamTagBadge(
                                    text = stringResource(Res.string.already_exam_manager_badge),
                                    color = Theme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (isLoadingMore) {
                        item(key = "servants_loading_more") {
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
private fun AddExamManagerSheetContentPreview() {
    Theme {
        AddExamManagerSheetContent(
            searchQuery = "",
            servants = listOf(
                ExamManager(
                    userId = "1",
                    code = "KH-104",
                    displayName = "مينا سمير",
                    fullName = "مينا سمير فؤاد",
                    phone = "01234567890",
                    email = null,
                    imageUrl = null,
                    canManageExams = true,
                    canManageMaterials = true,
                    canManageAllExamLevels = true,
                    responsibleDeaconsSchoolLevels = emptyList()
                ),
                ExamManager(
                    userId = "2",
                    code = "KH-205",
                    displayName = "جرجس عادل",
                    fullName = "جرجس عادل",
                    phone = "01098765432",
                    email = null,
                    imageUrl = null,
                    canManageExams = false,
                    canManageMaterials = false,
                    canManageAllExamLevels = false,
                    responsibleDeaconsSchoolLevels = emptyList()
                )
            ),
            isLoading = false,
            isLoadingMore = false,
            isError = false,
            onSearchQueryChange = {},
            onLoadMore = {},
            onRetry = {},
            onSelectServant = {}
        )
    }
}
