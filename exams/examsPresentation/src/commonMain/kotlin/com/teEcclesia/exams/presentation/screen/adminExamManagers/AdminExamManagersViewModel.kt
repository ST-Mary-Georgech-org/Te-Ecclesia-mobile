package com.teEcclesia.exams.presentation.screen.adminExamManagers

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.exams.domain.model.UpdateExamManagerPermissionsParam
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_manager_permissions_updated
import teecclesia.designsystem.generated.resources.failed_to_load_exam_managers
import teecclesia.designsystem.generated.resources.failed_to_load_levels
import teecclesia.designsystem.generated.resources.failed_to_update_exam_manager_permissions
import kotlin.time.Duration.Companion.milliseconds

class AdminExamManagersViewModel(
    private val examRepository: ExamRepository,
    private val lookupRepository: LookupRepository
) : BaseViewModel<AdminExamManagersUiState>(AdminExamManagersUiState()),
    AdminExamManagersInteractionListener {

    private var searchDebounceJob: Job? = null
    private var addSearchDebounceJob: Job? = null

    private val managersPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            examRepository.getExamManagers(
                search = state.value.searchQuery.trim().ifEmpty { null },
                includeAllServants = false,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updated = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.managers + pagedData.data
                }
                current.copy(
                    managers = updated,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.managers.isEmpty()) {
                    current.copy(isLoading = loading)
                } else {
                    current.copy(isLoadingMore = loading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.managers.isNotEmpty()
            updateState {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_exam_managers),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(managers = emptyList(), isError = false) }
        }
    )

    private val servantsPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            examRepository.getExamManagers(
                search = state.value.addSearchQuery.trim().ifEmpty { null },
                includeAllServants = true,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    allServants = current.allServants + pagedData.data,
                    isLoadingServants = false,
                    isLoadingMoreServants = false,
                    isServantsError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.allServants.isEmpty()) {
                    current.copy(isLoadingServants = loading)
                } else {
                    current.copy(isLoadingMoreServants = loading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.allServants.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingServants = false,
                    isLoadingMoreServants = false,
                    isServantsError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_exam_managers),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(allServants = emptyList(), isServantsError = false) }
        }
    )

    init {
        managersPaginator.loadNextItems()
        loadAvailableLevels()
    }

    private fun loadAvailableLevels() {
        updateState { it.copy(isLoadingLevels = true, isLevelsError = false) }
        launch(
            block = {
                val levels = lookupRepository.getDeaconsSchoolLevels(
                    query = null,
                    pageQuery = PageQuery(page = 0, size = LEVELS_PAGE_SIZE)
                ).data
                updateState {
                    it.copy(
                        availableLevels = levels,
                        isLoadingLevels = false,
                        isLevelsError = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoadingLevels = false, isLevelsError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_levels),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        managersPaginator.reset()
    }

    override fun onRetry() {
        managersPaginator.reset()
    }

    override fun onLoadMoreManagers() {
        managersPaginator.loadNextItems()
    }

    override fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            managersPaginator.reset()
        }
    }

    override fun onClickManager(manager: ExamManager) {
        openEditSheet(
            manager = manager,
            preEnableExams = manager.canManageExams,
            preEnableMaterials = manager.canManageMaterials
        )
    }

    private fun openEditSheet(
        manager: ExamManager,
        preEnableExams: Boolean,
        preEnableMaterials: Boolean
    ) {
        if (state.value.availableLevels.isEmpty() && !state.value.isLoadingLevels) {
            loadAvailableLevels()
        }
        updateState {
            it.copy(
                editingManager = manager,
                editCanManageExams = preEnableExams,
                editCanManageMaterials = preEnableMaterials,
                editCanManageAllLevels = manager.canManageAllExamLevels,
                editSelectedLevelIds = manager.responsibleDeaconsSchoolLevels.map { level -> level.id }.toSet()
            )
        }
    }

    override fun onDismissEditSheet() {
        if (state.value.isSavingPermissions) return
        updateState { it.copy(editingManager = null) }
    }

    override fun onEditCanManageExamsChange(enabled: Boolean) {
        updateState { it.copy(editCanManageExams = enabled) }
    }

    override fun onEditCanManageMaterialsChange(enabled: Boolean) {
        updateState { it.copy(editCanManageMaterials = enabled) }
    }

    override fun onEditCanManageAllLevelsChange(allLevels: Boolean) {
        updateState { it.copy(editCanManageAllLevels = allLevels) }
    }

    override fun onToggleEditLevel(level: LookupResponse) {
        updateState { current ->
            val updated = if (level.id in current.editSelectedLevelIds) {
                current.editSelectedLevelIds - level.id
            } else {
                current.editSelectedLevelIds + level.id
            }
            current.copy(editSelectedLevelIds = updated)
        }
    }

    override fun onRetryLoadLevels() {
        loadAvailableLevels()
    }

    override fun onClickSavePermissions() {
        val current = state.value
        val manager = current.editingManager ?: return
        if (!current.isSavePermissionsEnabled()) return

        val hasAnyManagementRole = current.editCanManageExams || current.editCanManageMaterials
        val param = UpdateExamManagerPermissionsParam(
            canManageExams = current.editCanManageExams,
            canManageMaterials = current.editCanManageMaterials,
            canManageAllExamLevels = if (hasAnyManagementRole) current.editCanManageAllLevels else false,
            responsibleDeaconsSchoolLevelIds = if (hasAnyManagementRole && !current.editCanManageAllLevels) {
                current.editSelectedLevelIds.toList()
            } else {
                emptyList()
            }
        )

        updateState { it.copy(isSavingPermissions = true) }

        launch(
            block = {
                examRepository.updateExamManagerPermissions(manager.userId, param)
                updateState {
                    it.copy(
                        isSavingPermissions = false,
                        editingManager = null
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.exam_manager_permissions_updated),
                    isSuccess = true
                )
                managersPaginator.reset()
            },
            onException = { throwable ->
                updateState { it.copy(isSavingPermissions = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_update_exam_manager_permissions),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickAddServant() {
        updateState { it.copy(isAddSheetVisible = true, addSearchQuery = "") }
        servantsPaginator.reset()
    }

    override fun onDismissAddSheet() {
        updateState { it.copy(isAddSheetVisible = false) }
    }

    override fun onAddSearchQueryChange(query: String) {
        updateState { it.copy(addSearchQuery = query) }
        addSearchDebounceJob?.cancel()
        addSearchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            servantsPaginator.reset()
        }
    }

    override fun onLoadMoreServants() {
        servantsPaginator.loadNextItems()
    }

    override fun onRetryServants() {
        servantsPaginator.reset()
    }

    override fun onSelectServantToEdit(servant: ExamManager) {
        updateState { it.copy(isAddSheetVisible = false) }
        openEditSheet(
            manager = servant,
            preEnableExams = true,
            preEnableMaterials = servant.canManageMaterials
        )
    }

    private companion object {
        const val PAGE_SIZE = 20
        const val LEVELS_PAGE_SIZE = 100
        const val SEARCH_DEBOUNCE_MS = 350L
    }
}
