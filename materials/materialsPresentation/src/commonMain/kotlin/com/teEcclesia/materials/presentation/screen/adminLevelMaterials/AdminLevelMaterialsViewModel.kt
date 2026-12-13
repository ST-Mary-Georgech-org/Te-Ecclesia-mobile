package com.teEcclesia.materials.presentation.screen.adminLevelMaterials

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.materials.api.AdminLevelActivityLogRoute
import com.teEcclesia.materials.api.AdminMaterialEditorRoute
import com.teEcclesia.materials.api.AdminMaterialInsightsRoute
import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.MaterialStatus
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.materials.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_materials

class AdminLevelMaterialsViewModel(
    private val levelId: Long,
    private val levelName: String,
    private val materialRepository: MaterialRepository
) : BaseViewModel<AdminLevelMaterialsUiState>(
    AdminLevelMaterialsUiState(levelId = levelId, levelName = levelName)
), AdminLevelMaterialsInteractionListener {

    private var searchDebounceJob: Job? = null

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            materialRepository.getAdminMaterials(
                levelId = levelId,
                status = current.selectedStatus,
                topicId = null,
                search = current.searchQuery.trim().ifEmpty { null },
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updated = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.materials + pagedData.data
                }
                current.copy(
                    materials = updated,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.materials.isEmpty()) {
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
                title = UiText.StringRes(Res.string.failed_to_load_materials),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(materials = emptyList(), isError = false) }
        }
    )

    init {
        paginator.loadNextItems()
        listenForEditorUpdates()
    }

    private fun listenForEditorUpdates() {
        viewModelScope.launch {
            getResult<Boolean>(MATERIAL_SAVED, consume = true).collectLatest { saved ->
                if (saved == true) {
                    onReload()
                }
            }
        }
    }

    override fun onSelectStatus(status: MaterialStatus?) {
        updateState { it.copy(selectedStatus = status) }
        paginator.reset()
    }

    override fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            paginator.reset()
        }
    }

    override fun onClickMaterial(material: AdminMaterial) {
        navigate(AdminMaterialEditorRoute(levelId = levelId, levelName = levelName, materialId = material.id))
    }

    override fun onClickInsights(material: AdminMaterial) {
        navigate(AdminMaterialInsightsRoute(materialId = material.id, materialTitle = material.title))
    }

    override fun onClickActivityLog() {
        navigate(AdminLevelActivityLogRoute(levelId = levelId, levelName = levelName))
    }

    override fun onClickCreateMaterial() {
        navigate(AdminMaterialEditorRoute(levelId = levelId, levelName = levelName, materialId = null))
    }

    override fun onReload() {
        updateState { it.copy(isRefreshing = true, isError = false) }
        paginator.reset()
    }

    override fun onLoadMore() {
        paginator.loadNextItems()
    }

    companion object {
        const val MATERIAL_SAVED = "material_saved"
        private const val PAGE_SIZE = 20
        private const val SEARCH_DEBOUNCE_MS = 350L
    }
}
