package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.sheet.LookupContentContainer
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.AdminBlockedUser
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.exam_filter_by_exam_level
import teecclesia.designsystem.generated.resources.exam_select_blocked_users
import teecclesia.designsystem.generated.resources.failed_to_load_users
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.no_users_found
import teecclesia.designsystem.generated.resources.search_users_hint

@Composable
fun SelectBlockedUsersSheet(
    isVisible: Boolean,
    searchQuery: String,
    filterByExamLevel: Boolean,
    availableUsers: List<AdminBlockedUser>,
    selectedUsers: List<AdminBlockedUser>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleFilterByExamLevel: () -> Unit,
    onToggleUser: (AdminBlockedUser) -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        horizontalPadding = 0.dp
    ) {
        SelectBlockedUsersSheetContent(
            searchQuery = searchQuery,
            filterByExamLevel = filterByExamLevel,
            availableUsers = availableUsers,
            selectedUsers = selectedUsers,
            isLoading = isLoading,
            isError = isError,
            isLoadingMore = isLoadingMore,
            onSearchQueryChange = onSearchQueryChange,
            onToggleFilterByExamLevel = onToggleFilterByExamLevel,
            onToggleUser = onToggleUser,
            onDismiss = onDismiss,
            onLoadMore = onLoadMore,
            onRetry = onRetry
        )
    }
}

@Composable
fun SelectBlockedUsersSheetContent(
    searchQuery: String,
    filterByExamLevel: Boolean,
    availableUsers: List<AdminBlockedUser>,
    selectedUsers: List<AdminBlockedUser>,
    isLoading: Boolean,
    isError: Boolean,
    isLoadingMore: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleFilterByExamLevel: () -> Unit,
    onToggleUser: (AdminBlockedUser) -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = availableUsers,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = stringResource(Res.string.exam_select_blocked_users),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            labelText = stringResource(Res.string.search_users_hint),
            trailingIcon = painterResource(Res.drawable.ic_search),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterByExamLevel,
                onClick = onToggleFilterByExamLevel,
                label = {
                    Text(
                        text = stringResource(Res.string.exam_filter_by_exam_level),
                        style = Theme.typography.labelMedium,
                        color = if (filterByExamLevel) {
                            Theme.colorScheme.onPrimaryContainer
                        } else {
                            Theme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LookupContentContainer(
            isLoading = isLoading,
            isError = isError,
            isEmpty = availableUsers.isEmpty(),
            errorMessage = stringResource(Res.string.failed_to_load_users),
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            if (availableUsers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_users_found),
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
                        .padding(horizontal = 16.dp)
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = availableUsers,
                        key = { it.id }
                    ) { user ->
                        val isSelected = selectedUsers.any { it.id == user.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Theme.colorScheme.surfaceVariant else Theme.colorScheme.surface
                                )
                                .clickableNoRipple { onToggleUser(user) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleUser(user) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name,
                                    style = Theme.typography.bodyLarge,
                                    color = Theme.colorScheme.onBackground
                                )
                                val subtitle = listOfNotNull(
                                    user.code,
                                    user.deaconsSchoolLevelName,
                                    user.deaconsSchoolYearName
                                ).joinToString(" • ")
                                if (subtitle.isNotBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = Theme.typography.labelSmall,
                                        color = Theme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (isLoadingMore) {
                        item(key = "loading_more_blocked_users") {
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}

@Preview
@Composable
private fun SelectBlockedUsersSheetContentPreview() {
    Theme {
        SelectBlockedUsersSheetContent(
            searchQuery = "",
            filterByExamLevel = true,
            availableUsers = listOf(
                AdminBlockedUser("1", "Mina George", "D-101", null, "Level 1", "Year 1"),
                AdminBlockedUser("2", "Bishoy Adel", "D-102", null, "Level 1", "Year 2")
            ),
            selectedUsers = listOf(
                AdminBlockedUser("1", "Mina George", "D-101", null, "Level 1", "Year 1")
            ),
            isLoading = false,
            isError = false,
            isLoadingMore = false,
            onSearchQueryChange = {},
            onToggleFilterByExamLevel = {},
            onToggleUser = {},
            onDismiss = {},
            onLoadMore = {},
            onRetry = {}
        )
    }
}
