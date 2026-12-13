package com.teEcclesia.materials.presentation.screen.adminLevelActivityLog

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.materials.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_activity_log

class AdminLevelActivityLogViewModel(
    private val levelId: Long,
    levelName: String,
    private val materialRepository: MaterialRepository
) : BaseViewModel<AdminLevelActivityLogUiState>(
    AdminLevelActivityLogUiState(levelId = levelId, levelName = levelName)
), AdminLevelActivityLogInteractionListener {

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            materialRepository.getLevelActivityLog(
                levelId = levelId,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updated = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.logs + pagedData.data
                }
                current.copy(
                    logs = updated,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.logs.isEmpty()) {
                    current.copy(isLoading = loading)
                } else {
                    current.copy(isLoadingMore = loading)
                }
            }
        },
        onError = { throwable ->
            updateState {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = true
                )
            }
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_load_activity_log),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(logs = emptyList(), isError = false) }
        }
    )

    init {
        paginator.loadNextItems()
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true, isError = false) }
        paginator.reset()
    }

    override fun onRetry() {
        paginator.reset()
    }

    override fun onLoadMore() {
        paginator.loadNextItems()
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
