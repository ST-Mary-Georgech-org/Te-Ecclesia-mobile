package com.teEcclesia.identity.presentation.screen.deaconsYearsSettings

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.api.UsersSearchRoute
import com.teEcclesia.identity.presentation.util.toPagedData
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_delete_school_year
import teecclesia.designsystem.generated.resources.failed_to_load_school_years
import teecclesia.designsystem.generated.resources.failed_to_save_school_year

class DeaconsSchoolYearsSettingsViewModel(
    private val lookupRepository: LookupRepository
) : BaseViewModel<DeaconsSchoolYearsSettingsUiState>(DeaconsSchoolYearsSettingsUiState()),
    DeaconsSchoolYearsSettingsInteractionListener {

    private val pageSize = 20

    private val yearsPaginator = createPaginator(
        loadPage = { page ->
            lookupRepository.getDeaconsSchoolYears(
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
                    years = current.years + items.data,
                    isLastPage = items.isLastPage,
                    totalSize = items.totalItems
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.years.isEmpty() && !current.isRefreshing) {
                    current.copy(isLoading = loading)
                } else if (!current.isRefreshing) {
                    current.copy(isPagingLoading = loading)
                } else {
                    current
                }
            }
        },
        onReset = {
            updateState { it.copy(years = emptyList(), isLastPage = false, totalSize = 0, isLoading = true) }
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
                    title = UiText.StringRes(Res.string.failed_to_load_school_years),
                    message = getLocalizedErrorMessage(t),
                    isSuccess = false
                )
            }
        }
    )

    init {
        yearsPaginator.loadNextItems()
    }

    override fun onLoadMore() {
        if (!state.value.isLastPage && !state.value.isPagingLoading && !state.value.isLoading) {
            yearsPaginator.loadNextItems()
        }
    }

    override fun onSearchQueryChanged(query: String) {
        updateState { copy(searchQuery = query) }
        yearsPaginator.reset()
    }

    override fun onClickAddYear() {
        updateState {
            copy(
                isAddEditSheetOpen = true,
                editingYear = null,
                yearNameInput = ""
            )
        }
    }

    override fun onYearNameChanged(name: String) {
        updateState { copy(yearNameInput = name) }
    }

    override fun onClickYear(year: LookupResponse) {
        navigate(
            UsersSearchRoute(
                deaconsSchoolYearId = year.id,
                deaconsSchoolYearName = year.name
            )
        )
    }

    override fun onClickEditYear(year: LookupResponse) {
        updateState {
            copy(
                isAddEditSheetOpen = true,
                editingYear = year,
                yearNameInput = year.name
            )
        }
    }

    override fun onClickDeleteYear(year: LookupResponse) {
        updateState {
            copy(
                isDeleteConfirmSheetOpen = true,
                deletingYear = year
            )
        }
    }

    override fun onClickSaveYear() {
        val input = state.value.yearNameInput.trim()
        if (input.isBlank()) return

        tryToCall(
            onStart = { updateState { copy(isActionLoading = true) } },
            block = {
                val editing = state.value.editingYear
                if (editing == null) {
                    lookupRepository.createDeaconsSchoolYear(name = input)
                } else {
                    lookupRepository.updateDeaconsSchoolYear(id = editing.id, name = input)
                }
            },
            onSuccess = {
                onDismissSheet()
                yearsPaginator.reset()
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_school_year),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(isActionLoading = false) } }
        )
    }

    override fun onConfirmYearDelete() {
        val year = state.value.deletingYear ?: return
        tryToCall(
            onStart = { updateState { copy(isActionLoading = true) } },
            block = { lookupRepository.deleteDeaconsSchoolYear(year.id) },
            onSuccess = {
                onDismissConfirmDialog()
                yearsPaginator.reset()
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_school_year),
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
                yearNameInput = "",
                isDeleteConfirmSheetOpen = false,
                deletingYear = null
            )
        }
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRetryLoad() {
        yearsPaginator.reset()
    }

    override fun onRefresh() {
        updateState { copy(isRefreshing = true) }
        yearsPaginator.reset()
    }
}
