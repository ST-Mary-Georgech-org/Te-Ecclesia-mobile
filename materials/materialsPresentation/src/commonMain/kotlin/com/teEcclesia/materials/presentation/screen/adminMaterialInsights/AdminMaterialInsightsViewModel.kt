package com.teEcclesia.materials.presentation.screen.adminMaterialInsights

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.materials.domain.model.MaterialStudentFilterStatus
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.materials.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_activity_log
import teecclesia.designsystem.generated.resources.failed_to_load_insights

class AdminMaterialInsightsViewModel(
    private val materialId: Long,
    materialTitle: String,
    private val materialRepository: MaterialRepository,
    private val lookupRepository: LookupRepository
) : BaseViewModel<AdminMaterialInsightsUiState>(
    AdminMaterialInsightsUiState(materialId = materialId, materialTitle = materialTitle)
), AdminMaterialInsightsInteractionListener {

    private var searchDebounceJob: Job? = null

    private val studentsPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            materialRepository.getMaterialStudentInsights(
                materialId = materialId,
                yearId = current.selectedYear?.id,
                status = current.selectedStudentStatus,
                search = current.studentSearchQuery.trim().ifEmpty { null },
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    students = current.students + pagedData.data,
                    isLoadingStudents = false,
                    isLoadingMoreStudents = false,
                    isStudentsError = false,
                    hasLoadedStudentsOnce = true
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.students.isEmpty()) {
                    current.copy(isLoadingStudents = loading)
                } else {
                    current.copy(isLoadingMoreStudents = loading)
                }
            }
        },
        onError = {
            updateState {
                it.copy(
                    isLoadingStudents = false,
                    isLoadingMoreStudents = false,
                    isStudentsError = true
                )
            }
        },
        onReset = {
            updateState { it.copy(students = emptyList(), isStudentsError = false) }
        }
    )

    private val activityPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            materialRepository.getMaterialActivityLog(
                materialId = materialId,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    activityLogs = current.activityLogs + pagedData.data,
                    isLoadingActivity = false,
                    isLoadingMoreActivity = false,
                    isActivityError = false,
                    hasLoadedActivityOnce = true
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.activityLogs.isEmpty()) {
                    current.copy(isLoadingActivity = loading)
                } else {
                    current.copy(isLoadingMoreActivity = loading)
                }
            }
        },
        onError = { throwable ->
            updateState {
                it.copy(
                    isLoadingActivity = false,
                    isLoadingMoreActivity = false,
                    isActivityError = true
                )
            }
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_load_activity_log),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(activityLogs = emptyList(), isActivityError = false) }
        }
    )

    init {
        loadOverview()
        loadYears()
    }

    private fun loadOverview() {
        updateState { it.copy(isLoadingOverview = true, isOverviewError = false) }
        launch(
            block = {
                val overview = materialRepository.getMaterialInsights(materialId)
                updateState {
                    it.copy(
                        overview = overview,
                        materialTitle = overview.materialTitle,
                        isLoadingOverview = false,
                        isOverviewError = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoadingOverview = false, isOverviewError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_insights),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun loadYears() {
        launch(
            block = {
                val years = lookupRepository.getDeaconsSchoolYears(
                    query = null,
                    pageQuery = PageQuery(page = 0, size = 50)
                ).data
                updateState { it.copy(availableYears = years) }
            },
            onException = { }
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onSelectTab(tab: InsightsTab) {
        updateState { it.copy(selectedTab = tab) }
        when (tab) {
            InsightsTab.OVERVIEW -> Unit
            InsightsTab.STUDENTS -> if (!state.value.hasLoadedStudentsOnce) {
                studentsPaginator.loadNextItems()
            }
            InsightsTab.ACTIVITY -> if (!state.value.hasLoadedActivityOnce) {
                activityPaginator.loadNextItems()
            }
        }
    }

    override fun onRetryOverview() {
        loadOverview()
    }

    override fun onStudentSearchChange(query: String) {
        updateState { it.copy(studentSearchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            studentsPaginator.reset()
        }
    }

    override fun onSelectStudentStatus(status: MaterialStudentFilterStatus) {
        updateState { it.copy(selectedStudentStatus = status) }
        studentsPaginator.reset()
    }

    override fun onClickYearFilter() {
        updateState { it.copy(isYearSheetVisible = true) }
    }

    override fun onSelectYear(year: LookupResponse?) {
        updateState { it.copy(selectedYear = year, isYearSheetVisible = false) }
        studentsPaginator.reset()
    }

    override fun onDismissYearSheet() {
        updateState { it.copy(isYearSheetVisible = false) }
    }

    override fun onLoadMoreStudents() {
        studentsPaginator.loadNextItems()
    }

    override fun onRetryStudents() {
        studentsPaginator.reset()
    }

    override fun onLoadMoreActivity() {
        activityPaginator.loadNextItems()
    }

    override fun onRetryActivity() {
        activityPaginator.reset()
    }

    companion object {
        private const val PAGE_SIZE = 20
        private const val SEARCH_DEBOUNCE_MS = 350L
    }
}
