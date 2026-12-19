package com.teEcclesia.exams.presentation.screen.adminLevelExams

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.api.AddEditBankQuestionRoute
import com.teEcclesia.exams.api.AddExamRoute
import com.teEcclesia.exams.api.AdminExamInsightsRoute
import com.teEcclesia.exams.api.AdminImportQuestionsRoute
import com.teEcclesia.exams.api.ManageTopicsRoute
import com.teEcclesia.exams.api.TakeExamRoute
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.AdminImportQuestionsViewModel.Companion.QUESTIONS_IMPORTED
import com.teEcclesia.exams.presentation.screen.manageTopics.ManageTopicsViewModel.Companion.TOPICS_UPDATED
import com.teEcclesia.designsystem.utils.ExcelFileSaver
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.materials.api.AdminMaterialEditorRoute
import com.teEcclesia.shared.domain.utils.PageQuery
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.excel_exported_successfully
import teecclesia.designsystem.generated.resources.failed_to_delete_question
import teecclesia.designsystem.generated.resources.failed_to_export_excel
import teecclesia.designsystem.generated.resources.failed_to_load_bank_questions
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.failed_to_load_topics
import teecclesia.designsystem.generated.resources.question_deleted_successfully

class AdminLevelExamsViewModel(
    private val levelId: Long,
    private val levelName: String,
    private val examRepository: ExamRepository,
    private val authorizationService: AuthorizationService
) : BaseViewModel<AdminLevelExamsUiState>(
    AdminLevelExamsUiState(levelId = levelId, levelName = levelName)
),
    AdminLevelExamsInteractionListener {

    private var searchDebounceJob: Job? = null
    private var hasLoadedExams = false

    private val examsPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            examRepository.getAdminExamsByLevel(
                levelId = levelId,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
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
            updateState {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = true
                )
            }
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

    private val bankPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            examRepository.getBankQuestions(
                levelId = levelId,
                topicId = current.selectedTopicFilter?.id,
                lessonId = current.selectedLessonFilter?.id,
                questionType = current.selectedTypeFilter,
                difficulty = current.selectedDifficultyFilter,
                search = current.searchQuery.trim().ifEmpty { null },
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updatedQuestions = if (current.isRefreshingBank) {
                    pagedData.data
                } else {
                    current.bankQuestions + pagedData.data
                }
                current.copy(
                    bankQuestions = updatedQuestions,
                    isLoadingBank = false,
                    isRefreshingBank = false,
                    isLoadingMoreBank = false,
                    isBankError = false,
                    hasLoadedBankOnce = true
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.bankQuestions.isEmpty()) {
                    current.copy(isLoadingBank = isLoading)
                } else {
                    current.copy(isLoadingMoreBank = isLoading)
                }
            }
        },
        onError = { throwable ->
            updateState {
                it.copy(
                    isLoadingBank = false,
                    isRefreshingBank = false,
                    isLoadingMoreBank = false,
                    isBankError = true
                )
            }
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_load_bank_questions),
                message = getLocalizedErrorMessage(throwable),
                isSuccess = false
            )
        },
        onReset = {
            updateState { it.copy(bankQuestions = emptyList(), isBankError = false) }
        }
    )

    init {
        observePermissions()
        loadTopics()
        listenForNavigationResults()
    }

    private fun observePermissions() {
        viewModelScope.launch {
            authorizationService.observeNavigationPermissions().collectLatest { permissions ->
                val tabs = buildList {
                    if (permissions.canManageMaterials) add(AdminLevelTab.MATERIALS)
                    if (permissions.canManageExams) {
                        add(AdminLevelTab.EXAMS)
                        add(AdminLevelTab.QUESTION_BANK)
                    }
                }.ifEmpty { listOf(AdminLevelTab.EXAMS, AdminLevelTab.QUESTION_BANK) }
                updateState { current ->
                    val nextTab = if (current.selectedTab in tabs) current.selectedTab else tabs.first()
                    current.copy(availableTabs = tabs, selectedTab = nextTab)
                }
                if (permissions.canManageExams && !hasLoadedExams) {
                    hasLoadedExams = true
                    examsPaginator.loadNextItems()
                }
            }
        }
    }

    private fun loadTopics() {
        updateState { it.copy(isLoadingTopics = true) }
        launch(
            block = {
                val topics = examRepository.getTopics(levelId)
                updateState { current ->
                    val updatedTopicFilter = current.selectedTopicFilter?.let { selected ->
                        topics.firstOrNull { it.id == selected.id }
                    }
                    val updatedLessonFilter = current.selectedLessonFilter?.let { selectedLesson ->
                        updatedTopicFilter?.lessons?.firstOrNull { it.id == selectedLesson.id }
                    }
                    current.copy(
                        topics = topics,
                        selectedTopicFilter = updatedTopicFilter,
                        selectedLessonFilter = updatedLessonFilter,
                        isLoadingTopics = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoadingTopics = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_topics),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun listenForNavigationResults() {
        viewModelScope.launch {
            getResult<Boolean>(EXAM_ADDED, consume = true).collectLatest { isAdded ->
                if (isAdded == true) {
                    updateState { it.copy(isRefreshing = true, isError = false) }
                    examsPaginator.reset()
                }
            }
        }
        viewModelScope.launch {
            getResult<Boolean>(BANK_QUESTION_SAVED, consume = true).collectLatest { saved ->
                if (saved == true) {
                    loadTopics()
                    refreshBank()
                }
            }
        }
        viewModelScope.launch {
            getResult<Boolean>(TOPICS_UPDATED, consume = true).collectLatest { updated ->
                if (updated == true) {
                    loadTopics()
                    if (state.value.hasLoadedBankOnce) {
                        refreshBank()
                    }
                }
            }
        }
        viewModelScope.launch {
            getResult<Boolean>(QUESTIONS_IMPORTED, consume = true).collectLatest { imported ->
                if (imported == true) {
                    loadTopics()
                    refreshBank()
                }
            }
        }
    }

    private fun refreshBank() {
        updateState { it.copy(isRefreshingBank = true, isBankError = false) }
        bankPaginator.reset()
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onSelectTab(tab: AdminLevelTab) {
        val shouldLoadBank = tab == AdminLevelTab.QUESTION_BANK && !state.value.hasLoadedBankOnce
        updateState { it.copy(selectedTab = tab) }
        if (shouldLoadBank) {
            bankPaginator.loadNextItems()
        }
    }

    override fun onClickPrimaryAdd() {
        when (state.value.selectedTab) {
            AdminLevelTab.MATERIALS -> navigate(
                AdminMaterialEditorRoute(levelId = levelId, levelName = levelName, materialId = null)
            )
            AdminLevelTab.EXAMS -> navigate(AddExamRoute(levelId = levelId, levelName = levelName))
            AdminLevelTab.QUESTION_BANK -> navigate(
                AddEditBankQuestionRoute(levelId = levelId, levelName = levelName, questionId = null)
            )
        }
    }

    override fun onClickExam(exam: AdminExamSummary) {
        navigate(
            AdminExamInsightsRoute(
                examId = exam.id,
                examTitle = exam.title,
                examType = exam.examType.name
            )
        )
    }

    override fun onClickPreviewExam(exam: AdminExamSummary) {
        navigate(TakeExamRoute(examId = exam.id, examTitle = exam.title, isPreview = true))
    }

    override fun onClickEditExam(exam: AdminExamSummary) {
        navigate(AddExamRoute(levelId = levelId, levelName = levelName, examId = exam.id))
    }

    override fun onClickEditBankQuestion(question: AdminBankQuestionSummary) {
        navigate(
            AddEditBankQuestionRoute(
                levelId = levelId,
                levelName = levelName,
                questionId = question.id
            )
        )
    }

    override fun onReload() {
        when (state.value.selectedTab) {
            AdminLevelTab.MATERIALS -> Unit
            AdminLevelTab.EXAMS -> {
                updateState { it.copy(isRefreshing = true, isError = false) }
                examsPaginator.reset()
            }

            AdminLevelTab.QUESTION_BANK -> {
                loadTopics()
                refreshBank()
            }
        }
    }

    override fun onLoadMoreExams() {
        examsPaginator.loadNextItems()
    }

    override fun onLoadMoreBankQuestions() {
        bankPaginator.loadNextItems()
    }

    override fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            refreshBank()
        }
    }

    override fun onClickTopicFilter() {
        updateState { it.copy(isTopicFilterSheetVisible = true) }
    }

    override fun onSelectTopicFilter(topic: QuestionTopic?) {
        updateState {
            it.copy(
                selectedTopicFilter = topic,
                selectedLessonFilter = null,
                isTopicFilterSheetVisible = false
            )
        }
        refreshBank()
    }

    override fun onDismissTopicFilterSheet() {
        updateState { it.copy(isTopicFilterSheetVisible = false) }
    }

    override fun onClickLessonFilter() {
        updateState { it.copy(isLessonFilterSheetVisible = true) }
    }

    override fun onSelectLessonFilter(lesson: QuestionTopicLesson?) {
        updateState {
            it.copy(
                selectedLessonFilter = lesson,
                isLessonFilterSheetVisible = false
            )
        }
        refreshBank()
    }

    override fun onDismissLessonFilterSheet() {
        updateState { it.copy(isLessonFilterSheetVisible = false) }
    }

    override fun onClickTypeFilter() {
        updateState { it.copy(isTypeFilterSheetVisible = true) }
    }

    override fun onSelectTypeFilter(type: QuestionType?) {
        updateState {
            it.copy(
                selectedTypeFilter = type,
                isTypeFilterSheetVisible = false
            )
        }
        refreshBank()
    }

    override fun onDismissTypeFilterSheet() {
        updateState { it.copy(isTypeFilterSheetVisible = false) }
    }

    override fun onClickDifficultyFilter() {
        updateState { it.copy(isDifficultyFilterSheetVisible = true) }
    }

    override fun onSelectDifficultyFilter(difficulty: QuestionDifficulty?) {
        updateState {
            it.copy(
                selectedDifficultyFilter = difficulty,
                isDifficultyFilterSheetVisible = false
            )
        }
        refreshBank()
    }

    override fun onDismissDifficultyFilterSheet() {
        updateState { it.copy(isDifficultyFilterSheetVisible = false) }
    }

    override fun onRequestDeleteBankQuestion(question: AdminBankQuestionSummary) {
        updateState { it.copy(questionPendingDelete = question) }
    }

    override fun onConfirmDeleteBankQuestion() {
        val question = state.value.questionPendingDelete ?: return
        updateState { it.copy(questionPendingDelete = null) }
        launch(
            block = {
                examRepository.deleteBankQuestion(question.id)
                updateState { current ->
                    current.copy(
                        bankQuestions = current.bankQuestions.filterNot { it.id == question.id }
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.question_deleted_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_question),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissDeleteBankQuestion() {
        updateState { it.copy(questionPendingDelete = null) }
    }

    override fun onClickManageTopics() {
        updateState { it.copy(isTopicFilterSheetVisible = false) }
        navigate(ManageTopicsRoute(levelId = levelId, levelName = levelName))
    }

    override fun onClickExportLevelExcel() {
        if (state.value.isExportingLevelExcel) return
        updateState { it.copy(isExportingLevelExcel = true) }
        launch(
            block = {
                val bytes = examRepository.exportLevelGradebookExcel(levelId = levelId, yearId = null)
                val saved = ExcelFileSaver.saveExcelFile(
                    suggestedName = ExcelFileSaver.buildSafeFileName(
                        title = levelName,
                        fallback = "level-$levelId",
                        suffix = "gradebook"
                    ),
                    bytes = bytes
                )
                updateState { it.copy(isExportingLevelExcel = false) }
                if (saved) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.excel_exported_successfully),
                        isSuccess = true
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isExportingLevelExcel = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_export_excel),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickImportQuestions() {
        navigate(AdminImportQuestionsRoute(levelId = levelId, levelName = levelName))
    }

    companion object {
        const val EXAM_ADDED = "exam_added"
        const val BANK_QUESTION_SAVED = "bank_question_saved"
        private const val PAGE_SIZE = 15
        private const val SEARCH_DEBOUNCE_MS = 350L
    }
}
