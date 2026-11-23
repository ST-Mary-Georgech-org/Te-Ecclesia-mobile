package com.teEcclesia.exams.presentation.screen.adminExamLevels

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.api.AdminLevelExamsRoute
import com.teEcclesia.exams.domain.model.DeaconsSchoolLevelWithExamCount
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_levels

class AdminExamLevelsViewModel(
    private val examRepository: ExamRepository
) : BaseViewModel<AdminExamLevelsUiState>(AdminExamLevelsUiState()),
    AdminExamLevelsInteractionListener {

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            examRepository.getLevelsWithExamCount(
                PageQuery(page = page, size = 15)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updatedLevels = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.levels + pagedData.data
                }
                current.copy(
                    levels = updatedLevels,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.levels.isEmpty()) {
                    current.copy(isLoading = isLoading)
                } else {
                    current.copy(isLoadingMore = isLoading)
                }
            }
        },
        onError = { throwable ->
            updateState { it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, isError = true) }
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_load_levels),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(levels = emptyList(), isError = false) }
        }
    )

    init {
        loadLevels()
    }

    private fun loadLevels() {
        paginator.loadNextItems()
    }

    override fun onClickLevel(level: DeaconsSchoolLevelWithExamCount) {
        navigate(AdminLevelExamsRoute(levelId = level.id, levelName = level.name))
    }

    override fun onReload() {
        updateState { it.copy(isRefreshing = true, isError = false) }
        paginator.reset()
    }

    override fun onLoadMoreLevels() {
        paginator.loadNextItems()
    }
}
