package com.teEcclesia.materials.presentation.screen.adminStorageUsage

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.materials.api.AdminMaterialEditorRoute
import com.teEcclesia.materials.domain.model.LargestAttachment
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.materials.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_storage_usage

class AdminStorageUsageViewModel(
    private val materialRepository: MaterialRepository
) : BaseViewModel<AdminStorageUsageUiState>(AdminStorageUsageUiState()),
    AdminStorageUsageInteractionListener {

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val response = materialRepository.getStorageUsage(PageQuery(page = page, size = PAGE_SIZE))
            updateState { it.copy(usage = response) }
            response.largestAttachments.toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updated = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.largestAttachments + pagedData.data
                }
                current.copy(
                    largestAttachments = updated,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.largestAttachments.isEmpty()) {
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
                title = UiText.StringRes(Res.string.failed_to_load_storage_usage),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(largestAttachments = emptyList(), isError = false) }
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

    override fun onClickAttachment(attachment: LargestAttachment) {
        navigate(
            AdminMaterialEditorRoute(
                levelId = attachment.levelId,
                levelName = attachment.levelName,
                materialId = attachment.materialId
            )
        )
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
