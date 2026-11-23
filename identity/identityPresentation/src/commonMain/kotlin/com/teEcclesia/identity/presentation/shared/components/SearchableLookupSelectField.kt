package com.teEcclesia.identity.presentation.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.Preview
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.none

@Composable
fun SearchableLookupSelectField(
    selectedItem: LookupResponse?,
    items: List<LookupResponse>,
    isSheetVisible: Boolean,
    onToggleSheet: (Boolean) -> Unit,
    onSelectItem: (LookupResponse) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLoadNextItems: () -> Unit,
    label: String,
    searchHint: String,
    emptyText: String,
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onClearItem: (() -> Unit)? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isLoadFailed: Boolean = false,
    errorText: String? = null
) {
    val listState = rememberLazyListState()
    val showClear = enabled && selectedItem != null && onClearItem != null

    Box(modifier = modifier.fillMaxWidth()) {
        CustomTextField(
            value = selectedItem?.name ?: "",
            onValueChange = {},
            labelText = label,
            modifier = Modifier.fillMaxWidth(),
            onClick = { if (enabled) onToggleSheet(true) },
            readOnly = true,
            enabled = false,
            errorText = errorText,
            trailingIcon = if (showClear) {
                painterResource(Res.drawable.ic_close)
            } else if (enabled) {
                painterResource(Res.drawable.ic_chevron_down)
            } else null,
            onTrailingIconClick = if (showClear) {
                { onClearItem() }
            } else null
        )

        BottomSheet(
            isVisible = isSheetVisible,
            onDismiss = { onToggleSheet(false) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = label,
                    style = Theme.typography.headlineSmall,
                    color = Theme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                CustomTextField(
                    value = searchQuery,
                    shape = RoundedCornerShape(28.dp),
                    onValueChange = onSearchQueryChange,
                    labelText = searchHint,
                    leadingIcon = painterResource(Res.drawable.ic_search),
                    backgroundColor = Theme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                LookupContentContainer(
                    isLoading = isLoading,
                    isError = isLoadFailed,
                    isEmpty = items.isEmpty(),
                    errorMessage = errorMessage,
                    onRetry = onRetry
                ) {
                    if (items.isEmpty() && onClearItem == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emptyText,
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
                                .height(300.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (onClearItem != null) {
                                item(key = "clear_selection") {
                                    val isSelected = selectedItem == null
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickableNoRipple {
                                                onClearItem()
                                                onToggleSheet(false)
                                            }
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.none),
                                            style = Theme.typography.bodyLarge,
                                            color = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (items.isEmpty()) {
                                item(key = "empty_results") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = emptyText,
                                            style = Theme.typography.bodyMedium,
                                            color = Theme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                items(items = items, key = { it.id }) { item ->
                                    val isSelected = selectedItem?.id == item.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickableNoRipple {
                                                onSelectItem(item)
                                                onToggleSheet(false)
                                            }
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = Theme.typography.bodyLarge,
                                            color = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (items.isNotEmpty()) {
                            PaginationTrigger(
                                list = items,
                                listState = listState,
                                remainingItemsToLoadNextPage = 5,
                                loadNextItems = onLoadNextItems
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SearchableLookupSelectFieldPreview() = Theme {
    Preview {
        SearchableLookupSelectField(
            selectedItem = LookupResponse(1, "المستوى الأول", emptyList()),
            items = listOf(
                LookupResponse(1, "المستوى الأول", emptyList()),
                LookupResponse(2, "المستوى الثاني", emptyList())
            ),
            isSheetVisible = false,
            onToggleSheet = {},
            onSelectItem = {},
            searchQuery = "",
            onSearchQueryChange = {},
            onLoadNextItems = {},
            label = "المستوى",
            searchHint = "بحث...",
            emptyText = "لا توجد نتائج",
            errorMessage = "خطأ",
            onRetry = {}
        )
    }
}
