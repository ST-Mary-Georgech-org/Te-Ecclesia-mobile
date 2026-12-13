package com.teEcclesia.exams.presentation.screen.adminExamManagers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.exams.domain.model.ExamManagerLevelSummary
import com.teEcclesia.exams.presentation.screen.adminExamManagers.components.AddExamManagerSheet
import com.teEcclesia.exams.presentation.screen.adminExamManagers.components.EditExamManagerPermissionsSheet
import com.teEcclesia.exams.presentation.screen.adminExamManagers.components.ExamManagerCard
import com.teEcclesia.exams.presentation.screen.adminExamManagers.components.ExamManagerCardShimmer
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.ExamsLoadingMoreItem
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_managers
import teecclesia.designsystem.generated.resources.failed_to_load_exam_managers
import teecclesia.designsystem.generated.resources.no_exam_managers_yet
import teecclesia.designsystem.generated.resources.search_servants_hint

@Composable
fun AdminExamManagersScreen(
    viewModel: AdminExamManagersViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminExamManagersContent(state = state, listener = viewModel)
}

@Composable
private fun AdminExamManagersContent(
    state: AdminExamManagersUiState,
    listener: AdminExamManagersInteractionListener
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.managers,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreManagers
    )

    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onRefresh,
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
                title = stringResource(Res.string.exam_managers),
                onClickBack = listener::onClickBack,
                onAddClick = listener::onClickAddServant
            )

            CustomTextField(
                value = state.searchQuery,
                onValueChange = listener::onSearchQueryChange,
                labelText = stringResource(Res.string.search_servants_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        repeat(5) {
                            ExamManagerCardShimmer()
                        }
                    }
                }

                state.isError -> {
                    ExamsErrorState(
                        message = stringResource(Res.string.failed_to_load_exam_managers),
                        onRetry = listener::onRetry,
                        modifier = Modifier.weight(1f)
                    )
                }

                state.managers.isEmpty() -> {
                    ExamsEmptyState(
                        message = stringResource(Res.string.no_exam_managers_yet),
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
                        items(items = state.managers, key = { it.userId }) { manager ->
                            ExamManagerCard(
                                manager = manager,
                                onClick = { listener.onClickManager(manager) }
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "managers_loading_more") {
                                ExamsLoadingMoreItem()
                            }
                        }
                    }
                }
            }
        }
    }

    EditExamManagerPermissionsSheet(
        manager = state.editingManager,
        canManageExams = state.editCanManageExams,
        canManageMaterials = state.editCanManageMaterials,
        canManageAllLevels = state.editCanManageAllLevels,
        selectedLevelIds = state.editSelectedLevelIds,
        availableLevels = state.availableLevels,
        isLoadingLevels = state.isLoadingLevels,
        isLevelsError = state.isLevelsError,
        isSaving = state.isSavingPermissions,
        isSaveEnabled = state.isSavePermissionsEnabled(),
        showLevelsRequiredError = state.isEditLevelsRequiredError(),
        onCanManageExamsChange = listener::onEditCanManageExamsChange,
        onCanManageMaterialsChange = listener::onEditCanManageMaterialsChange,
        onCanManageAllLevelsChange = listener::onEditCanManageAllLevelsChange,
        onToggleLevel = listener::onToggleEditLevel,
        onRetryLoadLevels = listener::onRetryLoadLevels,
        onSave = listener::onClickSavePermissions,
        onDismiss = listener::onDismissEditSheet
    )

    AddExamManagerSheet(
        isVisible = state.isAddSheetVisible,
        searchQuery = state.addSearchQuery,
        servants = state.allServants,
        isLoading = state.isLoadingServants,
        isLoadingMore = state.isLoadingMoreServants,
        isError = state.isServantsError,
        onSearchQueryChange = listener::onAddSearchQueryChange,
        onLoadMore = listener::onLoadMoreServants,
        onRetry = listener::onRetryServants,
        onSelectServant = listener::onSelectServantToEdit,
        onDismiss = listener::onDismissAddSheet
    )
}

@Preview
@Composable
private fun AdminExamManagersScreenPreview() {
    Theme {
        AdminExamManagersContent(
            state = AdminExamManagersUiState(
                isLoading = false,
                managers = listOf(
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
                        canManageAllExamLevels = false,
                        responsibleDeaconsSchoolLevels = listOf(
                            ExamManagerLevelSummary(1L, "المستوى الأول")
                        )
                    )
                )
            ),
            listener = object : AdminExamManagersInteractionListener {
                override fun onClickBack() = Unit
                override fun onRefresh() = Unit
                override fun onRetry() = Unit
                override fun onLoadMoreManagers() = Unit
                override fun onSearchQueryChange(query: String) = Unit
                override fun onClickManager(manager: ExamManager) = Unit
                override fun onDismissEditSheet() = Unit
                override fun onEditCanManageExamsChange(enabled: Boolean) = Unit
                override fun onEditCanManageMaterialsChange(enabled: Boolean) = Unit
                override fun onEditCanManageAllLevelsChange(allLevels: Boolean) = Unit
                override fun onToggleEditLevel(level: LookupResponse) = Unit
                override fun onRetryLoadLevels() = Unit
                override fun onClickSavePermissions() = Unit
                override fun onClickAddServant() = Unit
                override fun onDismissAddSheet() = Unit
                override fun onAddSearchQueryChange(query: String) = Unit
                override fun onLoadMoreServants() = Unit
                override fun onRetryServants() = Unit
                override fun onSelectServantToEdit(servant: ExamManager) = Unit
            }
        )
    }
}
