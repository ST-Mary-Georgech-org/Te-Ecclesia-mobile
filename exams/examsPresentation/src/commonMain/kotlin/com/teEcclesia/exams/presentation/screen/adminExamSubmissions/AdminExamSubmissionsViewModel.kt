package com.teEcclesia.exams.presentation.screen.adminExamSubmissions

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.api.AdminGradeSubmissionRoute
import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_submissions

class AdminExamSubmissionsViewModel(
    private val examId: Long,
    examTitle: String,
    private val examRepository: ExamRepository
) : BaseViewModel<AdminExamSubmissionsUiState>(
    AdminExamSubmissionsUiState(examId = examId, examTitle = examTitle)
),
    AdminExamSubmissionsInteractionListener {

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val response = examRepository.getExamSubmissions(
                examId = examId,
                status = state.value.selectedFilter,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            )
            updateState { current ->
                current.copy(
                    examTitle = response.examTitle,
                    totalScore = response.totalScore,
                    totalSubmissions = response.totalSubmissions,
                    pendingReviewCount = response.pendingReviewCount,
                    gradedCount = response.gradedCount,
                    archivedCount = response.archivedCount
                )
            }
            response.submissions.toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updated = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.submissions + pagedData.data
                }
                current.copy(
                    submissions = updated,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.submissions.isEmpty()) {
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
                title = UiText.StringRes(Res.string.failed_to_load_submissions),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(submissions = emptyList(), isError = false) }
        }
    )

    init {
        paginator.loadNextItems()
        listenForGradingSaved()
    }

    private fun listenForGradingSaved() {
        viewModelScope.launch {
            getResult<Boolean>(SUBMISSION_GRADED, consume = true).collectLatest { saved ->
                if (saved == true) {
                    onReload()
                }
            }
        }
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onSelectFilter(filter: AdminSubmissionFilterStatus) {
        if (state.value.selectedFilter == filter) return
        updateState { it.copy(selectedFilter = filter, isRefreshing = false, isError = false) }
        paginator.reset()
    }

    override fun onClickSubmission(submission: AdminSubmissionSummary) {
        navigate(
            AdminGradeSubmissionRoute(
                examId = examId,
                attemptId = submission.attemptId,
                studentName = submission.studentName
            )
        )
    }

    override fun onReload() {
        updateState { it.copy(isRefreshing = true, isError = false) }
        paginator.reset()
    }

    override fun onLoadMore() {
        paginator.loadNextItems()
    }

    companion object {
        const val SUBMISSION_GRADED = "submission_graded"
        private const val PAGE_SIZE = 15
    }
}
