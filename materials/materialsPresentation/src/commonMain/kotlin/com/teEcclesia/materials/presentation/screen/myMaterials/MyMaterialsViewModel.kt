package com.teEcclesia.materials.presentation.screen.myMaterials

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.materials.api.MaterialDetailsRoute
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.StudentMaterialSummary
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.materials.presentation.util.toPagedData
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_toggle_bookmark
import teecclesia.designsystem.generated.resources.failed_to_toggle_studied

class MyMaterialsViewModel(
    private val materialRepository: MaterialRepository,
    private val lookupRepository: LookupRepository,
    private val authorizationService: AuthorizationService
) : BaseViewModel<MyMaterialsUiState>(MyMaterialsUiState()), MyMaterialsInteractionListener {

    private var searchDebounceJob: Job? = null
    private var replaceListOnNextSuccess: Boolean = false

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            materialRepository.getStudentMaterials(
                levelId = current.selectedLevel?.id,
                topicId = current.selectedTopic?.id,
                lessonId = current.selectedLesson?.id,
                attachmentType = current.selectedAttachmentType,
                bookmarkedOnly = current.bookmarkedOnly,
                studied = if (current.unstudiedOnly) false else null,
                offlineOnly = current.offlineOnly,
                search = current.searchQuery.trim().ifEmpty { null },
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            val shouldReplace = replaceListOnNextSuccess || state.value.isRefreshing || state.value.isOfflineMode
            replaceListOnNextSuccess = false
            updateState { current ->
                val updated = if (shouldReplace) {
                    pagedData.data
                } else {
                    current.materials + pagedData.data
                }
                current.copy(
                    materials = updated,
                    isOfflineMode = false,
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
                    current.copy(isLoadingMore = loading && !current.isRefreshing && !replaceListOnNextSuccess)
                }
            }
        },
        onError = {
            handleLoadError()
        },
        onReset = {
            replaceListOnNextSuccess = true
            updateState { it.copy(isError = false) }
        }
    )

    init {
        preloadCachedMaterials()
        syncOfflineCacheInBackground()
        loadLevelsIfApplicable()
        loadTopicsForLevel(null)
        loadProgress()
        paginator.loadNextItems()
        listenForMaterialUpdates()
    }

    private fun preloadCachedMaterials() {
        launch(
            block = {
                val cached = filterCachedMaterials(
                    materialRepository.getCachedMaterialsOffline(state.value.selectedLevel?.id)
                )
                if (cached.isNotEmpty() && state.value.materials.isEmpty()) {
                    replaceListOnNextSuccess = true
                    updateState { current ->
                        if (current.materials.isEmpty()) {
                            current.copy(
                                materials = cached,
                                isLoading = false,
                                isError = false
                            )
                        } else {
                            current
                        }
                    }
                }
            },
            onException = { }
        )
    }

    private fun syncOfflineCacheInBackground() {
        launch(
            block = { materialRepository.syncOfflineCache() },
            onException = { }
        )
    }

    private fun loadLevelsIfApplicable() {
        val role = authorizationService.getUserRole()
        val canSelectLevels = role == UserRole.ADMIN ||
            (role == UserRole.KHADEM && (authorizationService.canManageAllExamLevels() || authorizationService.getResponsibleDeaconsLevelIds().isNotEmpty()))
        if (!canSelectLevels) return

        launch(
            block = {
                val allLevels = lookupRepository.getDeaconsSchoolLevels(
                    query = null,
                    pageQuery = PageQuery(page = 0, size = LEVELS_PAGE_SIZE)
                ).data
                val allowedIds = if (authorizationService.canManageAllExamLevels()) {
                    null
                } else {
                    authorizationService.getResponsibleDeaconsLevelIds().toSet()
                }
                val filteredLevels = if (allowedIds == null) {
                    allLevels
                } else {
                    allLevels.filter { it.id in allowedIds }
                }
                val initialLevel = filteredLevels.firstOrNull()
                updateState {
                    it.copy(
                        availableLevels = filteredLevels,
                        selectedLevel = it.selectedLevel ?: initialLevel
                    )
                }
                if (initialLevel != null) {
                    loadTopicsForLevel(initialLevel.id)
                    loadProgress()
                    paginator.reset()
                }
            },
            onException = { }
        )
    }

    private fun loadTopicsForLevel(levelId: Long?) {
        launch(
            block = {
                val topics = materialRepository.getStudentTopics(levelId)
                updateState { it.copy(topics = topics) }
            },
            onException = { }
        )
    }

    private fun loadProgress() {
        launch(
            block = {
                val progress = materialRepository.getMyProgress(state.value.selectedLevel?.id)
                updateState { it.copy(progress = progress) }
            },
            onException = { }
        )
    }

    private fun handleLoadError() {
        launch(
            block = {
                val cached = filterCachedMaterials(
                    materialRepository.getCachedMaterialsOffline(state.value.selectedLevel?.id)
                )
                replaceListOnNextSuccess = true
                updateState {
                    it.copy(
                        materials = cached,
                        isOfflineMode = true,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        isError = false
                    )
                }
            },
            onException = {
                updateState {
                    it.copy(
                        isOfflineMode = true,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        isError = false
                    )
                }
            }
        )
    }

    private fun filterCachedMaterials(
        items: List<StudentMaterialSummary>
    ): List<StudentMaterialSummary> {
        val current = state.value
        val normalizedSearch = current.searchQuery.trim().ifEmpty { null }?.lowercase()
        return items.filter { material ->
            (current.selectedTopic == null || material.topicId == current.selectedTopic.id) &&
                (current.selectedLesson == null || material.lessonId == current.selectedLesson.id) &&
                (current.selectedAttachmentType == null ||
                    material.attachments.any { it.attachmentType == current.selectedAttachmentType }) &&
                (!current.bookmarkedOnly || material.bookmarked) &&
                (!current.unstudiedOnly || !material.studied) &&
                (!current.offlineOnly || material.attachments.any { it.localOfflinePath != null }) &&
                (normalizedSearch == null ||
                    material.title.lowercase().contains(normalizedSearch) ||
                    material.description?.lowercase()?.contains(normalizedSearch) == true)
        }
    }

    private fun listenForMaterialUpdates() {
        viewModelScope.launch {
            getResult<Boolean>(MATERIAL_STATE_CHANGED, consume = true).collectLatest { changed ->
                if (changed == true) {
                    onReload()
                }
            }
        }
    }

    private fun applyFilterChange() {
        if (state.value.isOfflineMode) {
            handleLoadError()
        } else {
            paginator.reset()
        }
    }

    override fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            applyFilterChange()
        }
    }

    override fun onSelectAllFilter() {
        updateState {
            it.copy(
                bookmarkedOnly = false,
                unstudiedOnly = false,
                offlineOnly = false,
                selectedTopic = null,
                selectedLesson = null,
                selectedAttachmentType = null
            )
        }
        applyFilterChange()
    }

    override fun onToggleBookmarkedOnly() {
        updateState { it.copy(bookmarkedOnly = !it.bookmarkedOnly) }
        applyFilterChange()
    }

    override fun onToggleUnstudiedOnly() {
        updateState { it.copy(unstudiedOnly = !it.unstudiedOnly) }
        applyFilterChange()
    }

    override fun onToggleOfflineOnly() {
        updateState { it.copy(offlineOnly = !it.offlineOnly) }
        applyFilterChange()
    }

    override fun onClickLevelFilter() {
        updateState { it.copy(isLevelSheetVisible = true) }
    }

    override fun onSelectLevel(level: LookupResponse) {
        updateState {
            it.copy(
                selectedLevel = level,
                selectedTopic = null,
                selectedLesson = null,
                isLevelSheetVisible = false
            )
        }
        loadTopicsForLevel(level.id)
        loadProgress()
        applyFilterChange()
    }

    override fun onDismissLevelSheet() {
        updateState { it.copy(isLevelSheetVisible = false) }
    }

    override fun onClickTopicFilter() {
        updateState { it.copy(isTopicSheetVisible = true) }
    }

    override fun onSelectTopic(topic: QuestionTopic?) {
        updateState {
            it.copy(
                selectedTopic = topic,
                selectedLesson = null,
                isTopicSheetVisible = false
            )
        }
        applyFilterChange()
    }

    override fun onDismissTopicSheet() {
        updateState { it.copy(isTopicSheetVisible = false) }
    }

    override fun onClickLessonFilter() {
        updateState { it.copy(isLessonSheetVisible = true) }
    }

    override fun onSelectLesson(lesson: QuestionTopicLesson?) {
        updateState {
            it.copy(
                selectedLesson = lesson,
                isLessonSheetVisible = false
            )
        }
        applyFilterChange()
    }

    override fun onDismissLessonSheet() {
        updateState { it.copy(isLessonSheetVisible = false) }
    }

    override fun onClickTypeFilter() {
        updateState { it.copy(isTypeSheetVisible = true) }
    }

    override fun onSelectType(type: MaterialAttachmentType?) {
        updateState {
            it.copy(
                selectedAttachmentType = type,
                isTypeSheetVisible = false
            )
        }
        applyFilterChange()
    }

    override fun onDismissTypeSheet() {
        updateState { it.copy(isTypeSheetVisible = false) }
    }

    override fun onClickMaterial(material: StudentMaterialSummary) {
        navigate(MaterialDetailsRoute(materialId = material.id, materialTitle = material.title))
    }

    override fun onToggleStudied(material: StudentMaterialSummary) {
        if (material.id in state.value.togglingStudiedIds) return
        updateState { it.copy(togglingStudiedIds = it.togglingStudiedIds + material.id) }
        launch(
            block = {
                val result = materialRepository.toggleStudied(material.id)
                updateState { current ->
                    current.copy(
                        togglingStudiedIds = current.togglingStudiedIds - material.id,
                        materials = current.materials.map { item ->
                            if (item.id == material.id) item.copy(studied = result.studied) else item
                        }
                    )
                }
                loadProgress()
            },
            onException = { throwable ->
                updateState { it.copy(togglingStudiedIds = it.togglingStudiedIds - material.id) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_toggle_studied),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onToggleBookmark(material: StudentMaterialSummary) {
        if (material.id in state.value.togglingBookmarkIds) return
        updateState { it.copy(togglingBookmarkIds = it.togglingBookmarkIds + material.id) }
        launch(
            block = {
                val result = materialRepository.toggleBookmark(material.id)
                updateState { current ->
                    current.copy(
                        togglingBookmarkIds = current.togglingBookmarkIds - material.id,
                        materials = current.materials.map { item ->
                            if (item.id == material.id) item.copy(bookmarked = result.bookmarked) else item
                        }
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(togglingBookmarkIds = it.togglingBookmarkIds - material.id) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_toggle_bookmark),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onReload() {
        updateState { it.copy(isRefreshing = true, isError = false) }
        syncOfflineCacheInBackground()
        loadProgress()
        paginator.reset()
    }

    override fun onLoadMore() {
        paginator.loadNextItems()
    }

    companion object {
        const val MATERIAL_STATE_CHANGED = "material_state_changed"
        private const val PAGE_SIZE = 20
        private const val LEVELS_PAGE_SIZE = 100
        private const val SEARCH_DEBOUNCE_MS = 350L
    }
}
