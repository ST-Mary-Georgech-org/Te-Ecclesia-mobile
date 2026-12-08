package com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.api.UsersSearchRoute
import com.teEcclesia.identity.presentation.util.toPagedData
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_delete_level
import teecclesia.designsystem.generated.resources.failed_to_load_levels
import teecclesia.designsystem.generated.resources.failed_to_save_level

class DeaconsSchoolLevelsSettingsViewModel(
    private val lookupRepository: LookupRepository
) : BaseViewModel<DeaconsSchoolLevelsSettingsUiState>(DeaconsSchoolLevelsSettingsUiState()),
    DeaconsSchoolLevelsSettingsInteractionListener {

    private val pageSize = 20

    private val levelsPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getDeaconsSchoolLevels(
                query = state.value.searchQuery,
                pageQuery = PageQuery(page = page, size = pageSize)
            ).toPagedData()
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    isLoading = false,
                    isPagingLoading = false,
                    isRefreshing = false,
                    levels = current.levels + items.data,
                    isLastPage = items.isLastPage,
                    totalSize = items.totalItems
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.levels.isEmpty() && !current.isRefreshing) {
                    current.copy(isLoading = loading)
                } else if (!current.isRefreshing) {
                    current.copy(isPagingLoading = loading)
                } else {
                    current
                }
            }
        },
        onReset = {
            updateState { it.copy(levels = emptyList(), isLastPage = false, totalSize = 0, isLoading = true) }
        },
        onError = { throwable ->
            updateState { current ->
                current.copy(
                    isLoading = false,
                    isPagingLoading = false,
                    isRefreshing = false
                )
            }
            throwable?.let { t ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_levels),
                    message = getLocalizedErrorMessage(t),
                    isSuccess = false
                )
            }
        }
    )

    init {
        levelsPaginator.loadNextItems()
    }

    override fun onLoadMore() {
        if (!state.value.isLastPage && !state.value.isPagingLoading && !state.value.isLoading) {
            levelsPaginator.loadNextItems()
        }
    }

    override fun onSearchQueryChanged(query: String) {
        updateState { copy(searchQuery = query) }
        levelsPaginator.reset()
    }

    override fun onClickAddLevel() {
        updateState {
            copy(
                isAddEditSheetOpen = true,
                editingLevel = null,
                levelNameInput = ""
            )
        }
    }

    override fun onLevelNameChanged(name: String) {
        updateState { copy(levelNameInput = name) }
    }

    override fun onClickLevel(level: LookupResponse) {
        navigate(
            UsersSearchRoute(
                deaconsSchoolLevelId = level.id,
                deaconsSchoolLevelName = level.name
            )
        )
    }

    override fun onClickEditLevel(level: LookupResponse) {
        updateState {
            copy(
                isAddEditSheetOpen = true,
                editingLevel = level,
                levelNameInput = level.name
            )
        }
    }

    override fun onClickDeleteLevel(level: LookupResponse) {
        updateState {
            copy(
                isDeleteConfirmSheetOpen = true,
                deletingLevel = level
            )
        }
    }

    override fun onClickSaveLevel() {
        val input = state.value.levelNameInput.trim()
        if (input.isBlank()) return

        tryToCall(
            onStart = { updateState { copy(isActionLoading = true) } },
            block = {
                val editing = state.value.editingLevel
                if (editing == null) {
                    lookupRepository.createDeaconsSchoolLevel(name = input)
                } else {
                    lookupRepository.updateDeaconsSchoolLevel(id = editing.id, name = input)
                }
            },
            onSuccess = {
                onDismissSheet()
                levelsPaginator.reset()
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_level),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(isActionLoading = false) } }
        )
    }

    override fun onConfirmLevelDelete() {
        val level = state.value.deletingLevel ?: return
        tryToCall(
            onStart = { updateState { copy(isActionLoading = true) } },
            block = { lookupRepository.deleteDeaconsSchoolLevel(level.id) },
            onSuccess = {
                onDismissConfirmDialog()
                levelsPaginator.reset()
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_level),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = {
                updateState {
                    copy(
                        isActionLoading = false,
                        isDeleteConfirmSheetOpen = false
                    )
                }
            }
        )
    }

    override fun onDismissSheet() {
        updateState { copy(isAddEditSheetOpen = false) }
    }

    override fun onDismissConfirmDialog() {
        updateState {
            copy(
                isAddEditSheetOpen = false,
                levelNameInput = "",
                isDeleteConfirmSheetOpen = false,
                deletingLevel = null
            )
        }
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRetryLoad() {
        levelsPaginator.reset()
    }

    override fun onRefresh() {
        updateState { copy(isRefreshing = true) }
        levelsPaginator.reset()
    }
}
