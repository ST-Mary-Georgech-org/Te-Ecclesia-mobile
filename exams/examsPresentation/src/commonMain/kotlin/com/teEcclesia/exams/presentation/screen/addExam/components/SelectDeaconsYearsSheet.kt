package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.failed_to_load_school_years
import teecclesia.designsystem.generated.resources.no_years_found
import teecclesia.designsystem.generated.resources.select_target_years

@Composable
fun SelectDeaconsYearsSheet(
    isVisible: Boolean,
    availableYears: List<LookupResponse>,
    selectedYears: List<LookupResponse>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onToggleYear: (LookupResponse) -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        SelectDeaconsYearsContent(
            availableYears = availableYears,
            selectedYears = selectedYears,
            isLoading = isLoading,
            isError = isError,
            isLoadingMore = isLoadingMore,
            onToggleYear = onToggleYear,
            onDismiss = onDismiss,
            onLoadMore = onLoadMore,
            onRetry = onRetry
        )
    }
}

@Composable
fun SelectDeaconsYearsContent(
    availableYears: List<LookupResponse>,
    selectedYears: List<LookupResponse>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onToggleYear: (LookupResponse) -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = availableYears,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.select_target_years),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = availableYears.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_load_school_years),
            onRetry = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (availableYears.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_years_found),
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = availableYears,
                        key = { it.id }
                    ) { year ->
                        val isSelected = selectedYears.any { it.id == year.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) Theme.colorScheme.surfaceVariant else Theme.colorScheme.surface
                                )
                                .clickableNoRipple { onToggleYear(year) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleYear(year) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = year.name,
                                style = Theme.typography.bodyLarge,
                                color = Theme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (isLoadingMore) {
                        item(key = "loading_more_years") {
                            ExamsLoadingMoreItem()
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppButton(
            type = AppButtonType.Primary,
            text = stringResource(Res.string.confirm),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun SelectDeaconsYearsContentPreview() {
    Theme {
        SelectDeaconsYearsContent(
            availableYears = listOf(
                LookupResponse(id = 1L, name = "السنة الأولى", subItems = emptyList()),
                LookupResponse(id = 2L, name = "السنة الثانية", subItems = emptyList())
            ),
            selectedYears = listOf(
                LookupResponse(id = 1L, name = "السنة الأولى", subItems = emptyList())
            ),
            isLoading = false,
            isError = false,
            isLoadingMore = false,
            onToggleYear = {},
            onDismiss = {},
            onLoadMore = {},
            onRetry = {}
        )
    }
}
