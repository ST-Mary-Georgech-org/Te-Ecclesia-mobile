package com.teEcclesia.materials.presentation.screen.adminLevelActivityLog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.materials.domain.model.MaterialActivityAction
import com.teEcclesia.materials.domain.model.MaterialActivityLog
import com.teEcclesia.materials.presentation.screen.adminMaterialInsights.ActivityLogCard
import com.teEcclesia.materials.presentation.shared.MaterialCardShimmer
import com.teEcclesia.materials.presentation.shared.MaterialsEmptyState
import com.teEcclesia.materials.presentation.shared.MaterialsErrorState
import com.teEcclesia.materials.presentation.shared.MaterialsLoadingMoreItem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.activity_log
import teecclesia.designsystem.generated.resources.failed_to_load_activity_log
import teecclesia.designsystem.generated.resources.no_activity_logs

@Composable
fun AdminLevelActivityLogScreen(
    levelId: Long,
    levelName: String,
    viewModel: AdminLevelActivityLogViewModel = koinViewModel(
        parameters = { parametersOf(levelId, levelName) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminLevelActivityLogContent(state = state, listener = viewModel)
}

@Composable
private fun AdminLevelActivityLogContent(
    state: AdminLevelActivityLogUiState,
    listener: AdminLevelActivityLogInteractionListener
) {
    val listState = rememberLazyListState()
    PaginationTrigger(
        list = state.logs,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = "${state.levelName} - ${stringResource(Res.string.activity_log)}",
            onClickBack = listener::onClickBack
        )

        PullToRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = listener::onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(5) { MaterialCardShimmer() }
                    }
                }

                state.isError && state.logs.isEmpty() -> {
                    MaterialsErrorState(
                        message = stringResource(Res.string.failed_to_load_activity_log),
                        onRetry = listener::onRetry
                    )
                }

                state.logs.isEmpty() -> {
                    MaterialsEmptyState(
                        message = stringResource(Res.string.no_activity_logs)
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = state.logs, key = { it.id }) { log ->
                            ActivityLogCard(log = log)
                        }
                        if (state.isLoadingMore) {
                            item(key = "level_activity_loading_more") {
                                MaterialsLoadingMoreItem()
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
private fun AdminLevelActivityLogContentPreview() {
    Theme {
        AdminLevelActivityLogContent(
            state = AdminLevelActivityLogUiState(
                levelId = 1L,
                levelName = "Level 1",
                isLoading = false,
                logs = listOf(
                    MaterialActivityLog(
                        id = 1L,
                        materialId = 1L,
                        materialTitle = "Agpeya Intro",
                        levelId = 1L,
                        actorUserId = "u1",
                        actorName = "Mina",
                        action = MaterialActivityAction.PUBLISHED,
                        details = "Published with notification",
                        createdAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0))
                    )
                )
            ),
            listener = object : AdminLevelActivityLogInteractionListener {
                override fun onClickBack() = Unit
                override fun onRefresh() = Unit
                override fun onRetry() = Unit
                override fun onLoadMore() = Unit
            }
        )
    }
}
