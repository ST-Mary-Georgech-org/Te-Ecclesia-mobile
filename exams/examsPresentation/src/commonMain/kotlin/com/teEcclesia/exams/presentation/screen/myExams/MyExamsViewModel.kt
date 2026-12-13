package com.teEcclesia.exams.presentation.screen.myExams

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.api.AdminExamLevelsRoute
import com.teEcclesia.exams.api.StudentExamResultRoute
import com.teEcclesia.exams.api.TakeExamRoute
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.screen.adminExamLevels.ExamsRoleTab
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_submitted_successfully
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.failed_to_submit_exam

class MyExamsViewModel(
    private val examRepository: ExamRepository,
    private val authorizationService: AuthorizationService
) : BaseViewModel<MyExamsUiState>(MyExamsUiState()),
    MyExamsInteractionListener {

    private var hasLoadedExams = false

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            examRepository.getMyExams(
                PageQuery(page = page, size = 15)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updatedExams = if (current.isRefreshing) {
                    pagedData.data
                } else {
                    current.exams + pagedData.data
                }
                current.copy(
                    exams = updatedExams,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.exams.isEmpty()) {
                    current.copy(isLoading = isLoading)
                } else {
                    current.copy(isLoadingMore = isLoading)
                }
            }
        },
        onError = { throwable ->
            updateState { it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, isError = true) }
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_load_exams),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(exams = emptyList(), isError = false) }
        }
    )

    init {
        observePermissions()
        listenForExamSubmitted()
    }

    private fun observePermissions() {
        viewModelScope.launch {
            authorizationService.observeNavigationPermissions().collectLatest { permissions ->
                val showMaterials = permissions.hasReadableMaterialsAccess
                val showExams = permissions.hasStudentExamsAccess
                val canManageAny = permissions.canManageExams || permissions.canManageMaterials
                updateState { current ->
                    val nextTab = when {
                        current.selectedStudyTab == StudyTab.MATERIALS && !showMaterials && showExams -> StudyTab.EXAMS
                        current.selectedStudyTab == StudyTab.EXAMS && !showExams && showMaterials -> StudyTab.MATERIALS
                        else -> current.selectedStudyTab
                    }
                    current.copy(
                        selectedStudyTab = nextTab,
                        showMaterialsTab = showMaterials,
                        showExamsTab = showExams,
                        showRoleSwitcher = canManageAny && (showMaterials || showExams)
                    )
                }
                if (showExams && !hasLoadedExams) {
                    hasLoadedExams = true
                    paginator.loadNextItems()
                    syncPendingSubmissions(showErrorSnackbar = false)
                }
            }
        }
    }

    private fun syncPendingSubmissions(showErrorSnackbar: Boolean) {
        launch {
            val drafts = examRepository.getPendingSubmissionDrafts()
            updateState { it.copy(pendingDrafts = drafts) }
            drafts.forEach { draft ->
                submitPendingDraft(draft = draft, showErrorSnackbar = showErrorSnackbar)
            }
        }
    }

    private fun submitPendingDraft(draft: LocalExamDraft, showErrorSnackbar: Boolean) {
        val attemptId = draft.exam.attemptId
        if (attemptId in state.value.retryingAttemptIds) return
        updateState { it.copy(retryingAttemptIds = it.retryingAttemptIds + attemptId) }
        launch(
            block = {
                examRepository.submitLocalExamDraft(draft)
                val remainingDrafts = examRepository.getPendingSubmissionDrafts()
                updateState {
                    it.copy(
                        pendingDrafts = remainingDrafts,
                        retryingAttemptIds = it.retryingAttemptIds - attemptId
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.exam_submitted_successfully),
                    isSuccess = true
                )
                paginator.reset()
            },
            onException = { throwable ->
                updateState {
                    it.copy(
                        retryingAttemptIds = it.retryingAttemptIds - attemptId
                    )
                }
                if (showErrorSnackbar) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.failed_to_submit_exam),
                        message = getLocalizedErrorMessage(throwable),
                        isSuccess = false
                    )
                }
            }
        )
    }

    override fun onRetryPendingSubmission(draft: LocalExamDraft) {
        submitPendingDraft(draft = draft, showErrorSnackbar = true)
    }

    private fun listenForExamSubmitted() {
        viewModelScope.launch {
            getResult<Boolean>(EXAM_SUBMITTED, consume = true).collectLatest { isSubmitted ->
                if (isSubmitted == true) {
                    onReload()
                }
            }
        }
    }

    override fun onSelectStudyTab(tab: StudyTab) {
        updateState { it.copy(selectedStudyTab = tab) }
    }

    override fun onClickTakeExam(exam: StudentExamSummary) {
        if (exam.isResumableOrActive()) {
            navigate(TakeExamRoute(examId = exam.id, examTitle = exam.title))
        }
    }

    override fun onClickViewResult(exam: StudentExamSummary) {
        if (exam.canViewDetailedReview) {
            navigate(StudentExamResultRoute(examId = exam.id, examTitle = exam.title))
        }
    }

    override fun onSelectRoleTab(tab: ExamsRoleTab) {
        if (tab == ExamsRoleTab.MANAGE_EXAMS) {
            resetTo(AdminExamLevelsRoute)
        }
    }

    override fun onReload() {
        updateState { it.copy(isRefreshing = true, isError = false) }
        paginator.reset()
        syncPendingSubmissions(showErrorSnackbar = false)
    }

    override fun onLoadMoreExams() {
        paginator.loadNextItems()
    }

    companion object {
        const val EXAM_SUBMITTED = "exam_submitted"
    }
}
