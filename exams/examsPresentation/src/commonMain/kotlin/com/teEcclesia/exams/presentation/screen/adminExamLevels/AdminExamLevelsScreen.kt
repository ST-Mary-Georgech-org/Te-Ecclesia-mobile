package com.teEcclesia.exams.presentation.screen.adminExamLevels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount
import com.teEcclesia.exams.presentation.shared.components.ExamLevelCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.admin_exam_levels
import teecclesia.designsystem.generated.resources.exam_managers
import teecclesia.designsystem.generated.resources.exams_count
import teecclesia.designsystem.generated.resources.failed_to_load_levels
import teecclesia.designsystem.generated.resources.ic_arrow_right
import teecclesia.designsystem.generated.resources.ic_school
import teecclesia.designsystem.generated.resources.ic_user_settings
import teecclesia.designsystem.generated.resources.no_exam_levels_found

@Composable
fun AdminExamLevelsScreen(
    viewModel: AdminExamLevelsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminExamLevelsContent(state = state, listener = viewModel)
}

@Composable
private fun AdminExamLevelsContent(
    state: AdminExamLevelsUiState,
    listener: AdminExamLevelsInteractionListener
) {
    val listState = rememberLazyListState()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    PaginationTrigger(
        list = state.levels,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreLevels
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
                title = stringResource(Res.string.admin_exam_levels),
                trailingContent = if (state.isAdmin) {
                    {
                        IconButton(onClick = listener::onClickExamManagers) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_user_settings),
                                contentDescription = stringResource(Res.string.exam_managers),
                                tint = Theme.colorScheme.primary
                            )
                        }
                    }
                } else null
            )

            if (state.showRoleSwitcher) {
                AppSegmentedControl(
                    options = ExamsRoleTab.entries,
                    selectedOption = ExamsRoleTab.MANAGE_EXAMS,
                    onOptionSelected = listener::onSelectRoleTab,
                    getName = ExamsRoleTab::toLabelResource,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(6) {
                            ExamLevelCardShimmer()
                        }
                    }
                }
                state.isError && state.levels.isEmpty() -> {
                    ExamsErrorState(
                        message = stringResource(Res.string.failed_to_load_levels),
                        onRetry = listener::onReload
                    )
                }
                state.levels.isEmpty() -> {
                    ExamsEmptyState(
                        message = stringResource(Res.string.no_exam_levels_found)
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
                            items = state.levels,
                            key = { it.id }
                        ) { level ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Theme.colorScheme.surface)
                                    .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .clickableNoRipple { listener.onClickLevel(level) }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Theme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_school),
                                        contentDescription = null,
                                        tint = Theme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = level.name,
                                        style = Theme.typography.titleMedium,
                                        color = Theme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = stringResource(Res.string.exams_count, level.examCount),
                                        style = Theme.typography.bodyMedium,
                                        color = Theme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    painter = painterResource(Res.drawable.ic_arrow_right),
                                    contentDescription = null,
                                    tint = Theme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer {
                                            scaleX = if (isRtl) -1f else 1f
                                        }
                                )
                            }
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
private fun AdminExamLevelsScreenPreview() {
    Theme {
        AdminExamLevelsContent(
            state = AdminExamLevelsUiState(
                levels = listOf(
                    DeaconsSchoolLevelWithExamCount(id = 1L, name = "المستوى الأول", examCount = 3L),
                    DeaconsSchoolLevelWithExamCount(id = 2L, name = "المستوى الثاني", examCount = 0L)
                )
            ),
            listener = object : AdminExamLevelsInteractionListener {
                override fun onClickLevel(level: DeaconsSchoolLevelWithExamCount) = Unit
                override fun onSelectRoleTab(tab: ExamsRoleTab) = Unit
                override fun onClickExamManagers() = Unit
                override fun onReload() = Unit
                override fun onLoadMoreLevels() = Unit
            }
        )
    }
}
