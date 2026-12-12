package com.teEcclesia.exams.presentation.screen.addExam

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminBlockedUser
import com.teEcclesia.exams.domain.model.AdminExamAttendanceEvent
import com.teEcclesia.exams.domain.model.AdminExamDetail
import com.teEcclesia.exams.domain.model.CreateBlueprintRuleParam
import com.teEcclesia.exams.domain.model.CreateExamParam
import com.teEcclesia.exams.domain.model.CreatePinnedQuestionParam
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.screen.adminLevelExams.AdminLevelExamsViewModel.Companion.EXAM_ADDED
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.util.toPagedData
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.identity.domain.repository.AttendanceRepository
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_created_successfully
import teecclesia.designsystem.generated.resources.exam_updated_successfully
import teecclesia.designsystem.generated.resources.failed_to_create_exam
import teecclesia.designsystem.generated.resources.failed_to_load_bank_questions
import teecclesia.designsystem.generated.resources.failed_to_load_events
import teecclesia.designsystem.generated.resources.failed_to_load_exam_details
import teecclesia.designsystem.generated.resources.failed_to_load_school_years
import teecclesia.designsystem.generated.resources.failed_to_load_users
import teecclesia.designsystem.generated.resources.failed_to_update_exam
import kotlin.time.Duration.Companion.milliseconds

class AddExamViewModel(
    private val levelId: Long,
    levelName: String,
    private val examId: Long?,
    private val examRepository: ExamRepository,
    private val lookupRepository: LookupRepository,
    private val profileRepository: ProfileRepository,
    private val attendanceRepository: AttendanceRepository
) : BaseViewModel<AddExamUiState>(
    AddExamUiState(
        levelId = levelId,
        levelName = levelName,
        examId = examId
    )
),
    AddExamInteractionListener {

    private var nextLocalId = INITIAL_LOCAL_ID
    private var pinSearchDebounceJob: Job? = null
    private var blockedUserSearchDebounceJob: Job? = null
    private var eventSearchDebounceJob: Job? = null

    private fun nextId(): Int {
        nextLocalId += 1
        return nextLocalId
    }

    private val yearsPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            lookupRepository.getDeaconsSchoolYears(
                query = null,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                val updatedAvailable = current.availableYears + pagedData.data
                val pendingSet = current.pendingTargetYearIds.toSet()
                val newlyMatched = if (pendingSet.isNotEmpty()) {
                    pagedData.data.filter { it.id in pendingSet }
                } else {
                    emptyList()
                }
                val existingIds = current.selectedYears.map { it.id }.toSet()
                val mergedSelected = current.selectedYears + newlyMatched.filterNot { it.id in existingIds }
                val remainingPending = current.pendingTargetYearIds.filterNot { id ->
                    newlyMatched.any { it.id == id }
                }
                current.copy(
                    availableYears = updatedAvailable,
                    selectedYears = mergedSelected,
                    pendingTargetYearIds = remainingPending,
                    isLoadingYears = false,
                    isLoadingMoreYears = false,
                    isYearsLoadError = false
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.availableYears.isEmpty()) {
                    current.copy(isLoadingYears = isLoading)
                } else {
                    current.copy(isLoadingMoreYears = isLoading)
                }
            }
        },
        onError = { throwable ->
            val hadYears = state.value.availableYears.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingYears = false,
                    isLoadingMoreYears = false,
                    isYearsLoadError = !hadYears
                )
            }
            if (hadYears) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_school_years),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(availableYears = emptyList(), isYearsLoadError = false) }
        }
    )

    private val pinBankPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            examRepository.getBankQuestions(
                levelId = levelId,
                topicId = current.pinTopicFilter?.id,
                lessonId = null,
                questionType = null,
                difficulty = null,
                search = current.pinSearchQuery.trim().ifEmpty { null },
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    pinBankQuestions = current.pinBankQuestions + pagedData.data,
                    isLoadingPinBank = false,
                    isLoadingMorePinBank = false,
                    isPinBankError = false
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.pinBankQuestions.isEmpty()) {
                    current.copy(isLoadingPinBank = isLoading)
                } else {
                    current.copy(isLoadingMorePinBank = isLoading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.pinBankQuestions.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingPinBank = false,
                    isLoadingMorePinBank = false,
                    isPinBankError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_bank_questions),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(pinBankQuestions = emptyList(), isPinBankError = false) }
        }
    )

    private val blockedUsersPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            val result = profileRepository.getApprovedUsers(
                search = current.blockedUserSearchQuery.trim().ifEmpty { null },
                stageId = null,
                yearId = null,
                role = null,
                page = page,
                size = PAGE_SIZE,
                deaconsSchoolLevelId = if (current.filterBlockedUsersByLevel) levelId else null
            )
            PagedData(
                data = result.data.map { profile ->
                    AdminBlockedUser(
                        id = profile.id,
                        name = profile.fullName.ifBlank { profile.displayName },
                        code = profile.code.ifBlank { null },
                        imageUrl = profile.imageUrl,
                        deaconsSchoolLevelName = profile.deaconsSchoolLevel?.name,
                        deaconsSchoolYearName = profile.deaconsSchoolYear?.name
                    )
                },
                totalItems = result.totalItems,
                isLastPage = result.isLastPage
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    availableBlockedUsers = current.availableBlockedUsers + pagedData.data,
                    isLoadingBlockedUsers = false,
                    isLoadingMoreBlockedUsers = false,
                    isBlockedUsersError = false
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.availableBlockedUsers.isEmpty()) {
                    current.copy(isLoadingBlockedUsers = isLoading)
                } else {
                    current.copy(isLoadingMoreBlockedUsers = isLoading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.availableBlockedUsers.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingBlockedUsers = false,
                    isLoadingMoreBlockedUsers = false,
                    isBlockedUsersError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_users),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(availableBlockedUsers = emptyList(), isBlockedUsersError = false) }
        }
    )

    private val attendanceEventsPaginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            val current = state.value
            attendanceRepository.searchEvents(
                query = current.eventSearchQuery.trim().ifEmpty { null },
                serviceId = current.selectedServiceFilter?.id,
                fromDate = current.eventFromDateFilter,
                toDate = current.eventToDateFilter,
                managedOnly = false,
                pageQuery = PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { pagedData ->
            updateState { current ->
                current.copy(
                    availableAttendanceEvents = current.availableAttendanceEvents + pagedData.data,
                    isLoadingAttendanceEvents = false,
                    isLoadingMoreAttendanceEvents = false,
                    isAttendanceEventsError = false
                )
            }
        },
        onLoadUpdated = { isLoading ->
            updateState { current ->
                if (current.availableAttendanceEvents.isEmpty()) {
                    current.copy(isLoadingAttendanceEvents = isLoading)
                } else {
                    current.copy(isLoadingMoreAttendanceEvents = isLoading)
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.availableAttendanceEvents.isNotEmpty()
            updateState {
                it.copy(
                    isLoadingAttendanceEvents = false,
                    isLoadingMoreAttendanceEvents = false,
                    isAttendanceEventsError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_events),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(availableAttendanceEvents = emptyList(), isAttendanceEventsError = false) }
        }
    )

    init {
        yearsPaginator.loadNextItems()
        loadInitialData()
    }

    private fun loadInitialData() {
        updateState {
            it.copy(
                isLoadingInventory = true,
                isLoadingExam = examId != null,
                isLoadError = false
            )
        }
        launch(
            block = {
                val topics = examRepository.getTopics(levelId)
                val inventory = examRepository.getBankInventory(levelId)
                val examDetail = examId?.let { examRepository.getAdminExamDetail(it) }
                updateState { current ->
                    if (examDetail == null) {
                        current.copy(
                            topics = topics,
                            bankInventory = inventory,
                            isLoadingInventory = false,
                            isLoadingExam = false,
                            isLoadError = false
                        )
                    } else {
                        val matchedYears = current.availableYears.filter { it.id in examDetail.targetYearIds }
                        val matchedIds = matchedYears.map { it.id }.toSet()
                        val remainingPending = examDetail.targetYearIds.filterNot { it in matchedIds }
                        current.copy(
                            topics = topics,
                            bankInventory = inventory,
                            isLoadingInventory = false,
                            isLoadingExam = false,
                            isLoadError = false,
                            title = examDetail.title,
                            description = examDetail.description.orEmpty(),
                            examType = examDetail.examType,
                            defaultTopic = examDetail.defaultTopicId?.let { tid ->
                                topics.firstOrNull { it.id == tid }
                            },
                            totalScoreText = examDetail.totalScore.formatScore(),
                            passingScoreText = examDetail.passingScore?.formatScore().orEmpty(),
                            shuffleQuestions = examDetail.shuffleQuestions,
                            showQuestionPoints = examDetail.showQuestionPoints,
                            selectedYears = matchedYears,
                            pendingTargetYearIds = remainingPending,
                            startDate = examDetail.startAt.date,
                            startTime = examDetail.startAt.time,
                            endDate = examDetail.endAt.date,
                            endTime = examDetail.endAt.time,
                            durationMinutesText = examDetail.durationMinutes?.toString().orEmpty(),
                            resourceUrlText = examDetail.resourceUrl.orEmpty(),
                            resourceLabelText = examDetail.resourceLabel.orEmpty(),
                            structureItems = buildStructureItems(examDetail, topics),
                            blockedUsers = examDetail.blockedUsers,
                            minAttendancePercentageText = examDetail.minAttendancePercentage?.toString().orEmpty(),
                            selectedAttendanceEvents = examDetail.attendanceEvents
                        )
                    }
                }
            },
            onException = { throwable ->
                updateState {
                    it.copy(
                        isLoadingInventory = false,
                        isLoadingExam = false,
                        isLoadError = examId != null
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(
                        if (examId != null) {
                            Res.string.failed_to_load_exam_details
                        } else {
                            Res.string.failed_to_load_bank_questions
                        }
                    ),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun buildStructureItems(
        detail: AdminExamDetail,
        topics: List<QuestionTopic>
    ): List<ExamStructureItem> {
        val rules = detail.blueprintRules.map { rule ->
            rule.displayOrder to BlueprintRuleItem(
                localId = nextId(),
                topic = rule.topicId?.let { tid -> topics.firstOrNull { it.id == tid } },
                selectedLessons = rule.lessons,
                questionType = rule.questionType,
                difficulty = rule.difficulty,
                questionCount = rule.questionCount
            )
        }
        val pinned = detail.pinnedQuestions.map { item ->
            item.displayOrder to PinnedQuestionItem(
                localId = nextId(),
                question = AdminBankQuestionSummary(
                    id = item.questionId,
                    levelId = detail.levelId,
                    topicId = null,
                    topicName = null,
                    lessonId = null,
                    lessonNumber = null,
                    lessonTitle = null,
                    questionType = item.questionType,
                    difficulty = item.difficulty,
                    questionText = item.questionText,
                    basePoints = item.basePoints,
                    isAutoGraded = false,
                    hasImage = false,
                    hasHint = false,
                    version = 1,
                    createdAt = detail.startAt
                )
            )
        }
        return (rules + pinned).sortedBy { it.first }.map { it.second }
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onReload() {
        loadInitialData()
    }

    override fun onTitleChange(title: String) {
        updateState { it.copy(title = title) }
    }

    override fun onDescriptionChange(description: String) {
        updateState { it.copy(description = description) }
    }

    override fun onExamTypeChange(examType: ExamType) {
        if (examId != null) return
        updateState { it.copy(examType = examType) }
    }

    override fun onClickSelectYears() {
        updateState { it.copy(isYearsSheetVisible = true) }
    }

    override fun onDismissYearsSheet() {
        updateState { it.copy(isYearsSheetVisible = false) }
    }

    override fun onToggleYear(year: LookupResponse) {
        updateState { current ->
            val exists = current.selectedYears.any { it.id == year.id }
            val updated = if (exists) {
                current.selectedYears.filterNot { it.id == year.id }
            } else {
                current.selectedYears + year
            }
            current.copy(
                selectedYears = updated,
                pendingTargetYearIds = current.pendingTargetYearIds.filterNot { it == year.id }
            )
        }
    }

    override fun onRemoveYear(year: LookupResponse) {
        updateState { current ->
            current.copy(
                selectedYears = current.selectedYears.filterNot { it.id == year.id },
                pendingTargetYearIds = current.pendingTargetYearIds.filterNot { it == year.id }
            )
        }
    }

    override fun onLoadMoreYears() {
        yearsPaginator.loadNextItems()
    }

    override fun onRetryLoadYears() {
        yearsPaginator.reset()
    }

    override fun onClickStartDate() {
        updateState { it.copy(isStartDatePickerVisible = true) }
    }

    override fun onStartDateSelected(date: LocalDate) {
        updateState { it.copy(startDate = date, isStartDatePickerVisible = false) }
    }

    override fun onDismissStartDate() {
        updateState { it.copy(isStartDatePickerVisible = false) }
    }

    override fun onClickStartTime() {
        updateState { it.copy(isStartTimePickerVisible = true) }
    }

    override fun onStartTimeSelected(time: LocalTime) {
        updateState { it.copy(startTime = time, isStartTimePickerVisible = false) }
    }

    override fun onDismissStartTime() {
        updateState { it.copy(isStartTimePickerVisible = false) }
    }

    override fun onClickEndDate() {
        updateState { it.copy(isEndDatePickerVisible = true) }
    }

    override fun onEndDateSelected(date: LocalDate) {
        updateState { it.copy(endDate = date, isEndDatePickerVisible = false) }
    }

    override fun onDismissEndDate() {
        updateState { it.copy(isEndDatePickerVisible = false) }
    }

    override fun onClickEndTime() {
        updateState { it.copy(isEndTimePickerVisible = true) }
    }

    override fun onEndTimeSelected(time: LocalTime) {
        updateState { it.copy(endTime = time, isEndTimePickerVisible = false) }
    }

    override fun onDismissEndTime() {
        updateState { it.copy(isEndTimePickerVisible = false) }
    }

    override fun onClickDefaultTopic() {
        updateState { it.copy(isDefaultTopicSheetVisible = true) }
    }

    override fun onSelectDefaultTopic(topic: QuestionTopic?) {
        updateState {
            it.copy(
                defaultTopic = topic,
                isDefaultTopicSheetVisible = false
            )
        }
    }

    override fun onDismissDefaultTopicSheet() {
        updateState { it.copy(isDefaultTopicSheetVisible = false) }
    }

    override fun onTotalScoreChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateState { it.copy(totalScoreText = filtered) }
        }
    }

    override fun onPassingScoreChange(text: String) {
        val filtered = text.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateState { it.copy(passingScoreText = filtered) }
        }
    }

    override fun onShuffleQuestionsChange(shuffle: Boolean) {
        updateState { it.copy(shuffleQuestions = shuffle) }
    }

    override fun onShowQuestionPointsChange(show: Boolean) {
        updateState { it.copy(showQuestionPoints = show) }
    }

    override fun onDurationMinutesChange(text: String) {
        val filtered = text.filter { it.isDigit() }
        updateState { it.copy(durationMinutesText = filtered) }
    }

    override fun onResourceUrlChange(text: String) {
        updateState { it.copy(resourceUrlText = text) }
    }

    override fun onResourceLabelChange(text: String) {
        updateState { it.copy(resourceLabelText = text) }
    }

    override fun onClickAddBlueprintRule() {
        updateState { current ->
            val targetTopic = current.defaultTopic
            val existingKeys = current.structureItems
                .filterIsInstance<BlueprintRuleItem>()
                .map { Triple<Long?, QuestionType?, QuestionDifficulty?>(it.topic?.id, it.questionType, it.difficulty) }
                .toSet()

            val candidateFromInventory = current.bankInventory
                .filter { targetTopic == null || it.topicId == targetTopic.id }
                .filter { it.count > 0 }
                .firstOrNull {
                    Triple<Long?, QuestionType?, QuestionDifficulty?>(
                        targetTopic?.id,
                        it.questionType,
                        it.difficulty
                    ) !in existingKeys
                }

            val fallbackPair = if (candidateFromInventory != null) {
                candidateFromInventory.questionType to candidateFromInventory.difficulty
            } else {
                findUnusedTypeDifficulty(targetTopic?.id, existingKeys)
            }

            val newRule = BlueprintRuleItem(
                localId = nextId(),
                topic = targetTopic,
                selectedLessons = emptyList(),
                questionType = fallbackPair.first,
                difficulty = fallbackPair.second,
                questionCount = 1
            )
            current.copy(structureItems = current.structureItems + newRule)
        }
    }

    private fun findUnusedTypeDifficulty(
        topicId: Long?,
        existingKeys: Set<Triple<Long?, QuestionType?, QuestionDifficulty?>>
    ): Pair<QuestionType, QuestionDifficulty> {
        for (type in QuestionType.entries) {
            for (diff in QuestionDifficulty.entries) {
                if (Triple(topicId, type, diff) !in existingKeys) {
                    return type to diff
                }
            }
        }
        return QuestionType.MULTIPLE_CHOICE_SINGLE to QuestionDifficulty.MEDIUM
    }

    override fun onClickPinQuestion() {
        updateState { current ->
            current.copy(
                isPinSheetVisible = true,
                pinTopicFilter = current.defaultTopic
            )
        }
        pinBankPaginator.reset()
    }

    override fun onMoveStructureItemUp(localId: Int) {
        moveStructureItem(localId, -1)
    }

    override fun onMoveStructureItemDown(localId: Int) {
        moveStructureItem(localId, 1)
    }

    private fun moveStructureItem(localId: Int, delta: Int) {
        updateState { current ->
            val index = current.structureItems.indexOfFirst { it.localId == localId }
            val targetIndex = index + delta
            if (index !in current.structureItems.indices || targetIndex !in current.structureItems.indices) {
                return@updateState current
            }
            val mutable = current.structureItems.toMutableList()
            val moved = mutable.removeAt(index)
            mutable.add(targetIndex, moved)
            current.copy(structureItems = mutable)
        }
    }

    override fun onRemoveStructureItem(localId: Int) {
        updateState { current ->
            current.copy(
                structureItems = current.structureItems.filterNot { it.localId == localId }
            )
        }
    }

    override fun onRuleCountChange(localId: Int, count: Int) {
        val safeCount = count.coerceAtLeast(1)
        updateState { current ->
            current.copy(
                structureItems = current.structureItems.map { item ->
                    if (item is BlueprintRuleItem && item.localId == localId) {
                        item.copy(questionCount = safeCount)
                    } else {
                        item
                    }
                }
            )
        }
    }

    override fun onClickRuleTopic(localId: Int) {
        updateState { it.copy(editingRuleLocalId = localId, isRuleTopicSheetVisible = true) }
    }

    override fun onSelectRuleTopic(topic: QuestionTopic?) {
        updateState { current ->
            val targetId = current.editingRuleLocalId
            current.copy(
                structureItems = current.structureItems.map { item ->
                    if (item is BlueprintRuleItem && item.localId == targetId) {
                        val nextLessons = if (item.topic?.id == topic?.id) {
                            item.selectedLessons
                        } else {
                            emptyList()
                        }
                        item.copy(topic = topic, selectedLessons = nextLessons)
                    } else {
                        item
                    }
                },
                editingRuleLocalId = null,
                isRuleTopicSheetVisible = false
            )
        }
    }

    override fun onDismissRuleTopicSheet() {
        updateState { it.copy(editingRuleLocalId = null, isRuleTopicSheetVisible = false) }
    }

    override fun onClickRuleLessons(localId: Int) {
        updateState { it.copy(editingRuleLocalId = localId, isRuleLessonsSheetVisible = true) }
    }

    override fun onToggleRuleLesson(lesson: QuestionTopicLesson) {
        updateState { current ->
            val targetId = current.editingRuleLocalId
            current.copy(
                structureItems = current.structureItems.map { item ->
                    if (item is BlueprintRuleItem && item.localId == targetId) {
                        val exists = item.selectedLessons.any { it.id == lesson.id }
                        val updatedLessons = if (exists) {
                            item.selectedLessons.filterNot { it.id == lesson.id }
                        } else {
                            item.selectedLessons + lesson
                        }
                        item.copy(selectedLessons = updatedLessons)
                    } else {
                        item
                    }
                }
            )
        }
    }

    override fun onSelectAllRuleLessons() {
        updateState { current ->
            val targetId = current.editingRuleLocalId
            current.copy(
                structureItems = current.structureItems.map { item ->
                    if (item is BlueprintRuleItem && item.localId == targetId) {
                        item.copy(selectedLessons = emptyList())
                    } else {
                        item
                    }
                },
                editingRuleLocalId = null,
                isRuleLessonsSheetVisible = false
            )
        }
    }

    override fun onDismissRuleLessonsSheet() {
        updateState { it.copy(editingRuleLocalId = null, isRuleLessonsSheetVisible = false) }
    }

    override fun onClickRuleType(localId: Int) {
        updateState { it.copy(editingRuleLocalId = localId, isRuleTypeSheetVisible = true) }
    }

    override fun onSelectRuleType(type: QuestionType?) {
        updateState { current ->
            val targetId = current.editingRuleLocalId
            current.copy(
                structureItems = current.structureItems.map { item ->
                    if (item is BlueprintRuleItem && item.localId == targetId) {
                        item.copy(questionType = type)
                    } else {
                        item
                    }
                },
                editingRuleLocalId = null,
                isRuleTypeSheetVisible = false
            )
        }
    }

    override fun onDismissRuleTypeSheet() {
        updateState { it.copy(editingRuleLocalId = null, isRuleTypeSheetVisible = false) }
    }

    override fun onClickRuleDifficulty(localId: Int) {
        updateState { it.copy(editingRuleLocalId = localId, isRuleDifficultySheetVisible = true) }
    }

    override fun onSelectRuleDifficulty(difficulty: QuestionDifficulty?) {
        updateState { current ->
            val targetId = current.editingRuleLocalId
            current.copy(
                structureItems = current.structureItems.map { item ->
                    if (item is BlueprintRuleItem && item.localId == targetId) {
                        item.copy(difficulty = difficulty)
                    } else {
                        item
                    }
                },
                editingRuleLocalId = null,
                isRuleDifficultySheetVisible = false
            )
        }
    }

    override fun onDismissRuleDifficultySheet() {
        updateState { it.copy(editingRuleLocalId = null, isRuleDifficultySheetVisible = false) }
    }

    override fun onDismissPinSheet() {
        updateState { it.copy(isPinSheetVisible = false) }
    }

    override fun onPinSearchQueryChange(query: String) {
        updateState { it.copy(pinSearchQuery = query) }
        pinSearchDebounceJob?.cancel()
        pinSearchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            pinBankPaginator.reset()
        }
    }

    override fun onPinTopicFilterChange(topic: QuestionTopic?) {
        updateState { it.copy(pinTopicFilter = topic) }
        pinBankPaginator.reset()
    }

    override fun onSelectPinQuestion(question: AdminBankQuestionSummary) {
        updateState { current ->
            val alreadyPinned = current.structureItems
                .filterIsInstance<PinnedQuestionItem>()
                .any { it.question.id == question.id }
            if (alreadyPinned) {
                current.copy(isPinSheetVisible = false)
            } else {
                current.copy(
                    structureItems = current.structureItems + PinnedQuestionItem(
                        localId = nextId(),
                        question = question
                    ),
                    isPinSheetVisible = false
                )
            }
        }
    }

    override fun onLoadMorePinQuestions() {
        pinBankPaginator.loadNextItems()
    }

    override fun onRetryPinQuestions() {
        pinBankPaginator.reset()
    }

    override fun onClickSelectBlockedUsers() {
        updateState { it.copy(isBlockedUsersSheetVisible = true) }
        blockedUsersPaginator.reset()
    }

    override fun onDismissBlockedUsersSheet() {
        updateState { it.copy(isBlockedUsersSheetVisible = false) }
    }

    override fun onBlockedUserSearchQueryChange(query: String) {
        updateState { it.copy(blockedUserSearchQuery = query) }
        blockedUserSearchDebounceJob?.cancel()
        blockedUserSearchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            blockedUsersPaginator.reset()
        }
    }

    override fun onToggleFilterBlockedUsersByLevel() {
        updateState { it.copy(filterBlockedUsersByLevel = !it.filterBlockedUsersByLevel) }
        blockedUsersPaginator.reset()
    }

    override fun onToggleBlockedUser(user: AdminBlockedUser) {
        updateState { current ->
            val exists = current.blockedUsers.any { it.id == user.id }
            val updated = if (exists) {
                current.blockedUsers.filterNot { it.id == user.id }
            } else {
                current.blockedUsers + user
            }
            current.copy(blockedUsers = updated)
        }
    }

    override fun onRemoveBlockedUser(user: AdminBlockedUser) {
        updateState { current ->
            current.copy(blockedUsers = current.blockedUsers.filterNot { it.id == user.id })
        }
    }

    override fun onLoadMoreBlockedUsers() {
        blockedUsersPaginator.loadNextItems()
    }

    override fun onRetryBlockedUsers() {
        blockedUsersPaginator.reset()
    }

    override fun onMinAttendancePercentageChange(text: String) {
        val digits = text.filter { it.isDigit() }.take(3)
        updateState { it.copy(minAttendancePercentageText = digits) }
    }

    override fun onClickSelectAttendanceEvents() {
        updateState { it.copy(isAttendanceEventsSheetVisible = true) }
        if (state.value.availableServices.isEmpty()) {
            loadServicesForFilter()
        }
        attendanceEventsPaginator.reset()
    }

    private fun loadServicesForFilter() {
        launch(
            block = {
                val services = attendanceRepository.getServices(page = 0, size = 100).data
                updateState { it.copy(availableServices = services) }
            },
            onException = {}
        )
    }

    override fun onDismissAttendanceEventsSheet() {
        updateState {
            it.copy(
                isAttendanceEventsSheetVisible = false,
                isServiceFilterDropdownExpanded = false
            )
        }
    }

    override fun onEventSearchQueryChange(query: String) {
        updateState { it.copy(eventSearchQuery = query) }
        eventSearchDebounceJob?.cancel()
        eventSearchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            attendanceEventsPaginator.reset()
        }
    }

    override fun onToggleServiceFilterDropdown() {
        updateState { it.copy(isServiceFilterDropdownExpanded = !it.isServiceFilterDropdownExpanded) }
    }

    override fun onDismissServiceFilterDropdown() {
        updateState { it.copy(isServiceFilterDropdownExpanded = false) }
    }

    override fun onSelectServiceFilter(service: ChurchService?) {
        updateState {
            it.copy(
                selectedServiceFilter = service,
                isServiceFilterDropdownExpanded = false
            )
        }
        attendanceEventsPaginator.reset()
    }

    override fun onClickEventFromDate() {
        updateState { it.copy(isEventFromDatePickerVisible = true) }
    }

    override fun onEventFromDateSelected(date: LocalDate) {
        updateState { it.copy(eventFromDateFilter = date, isEventFromDatePickerVisible = false) }
        attendanceEventsPaginator.reset()
    }

    override fun onClearEventFromDate() {
        updateState { it.copy(eventFromDateFilter = null) }
        attendanceEventsPaginator.reset()
    }

    override fun onDismissEventFromDatePicker() {
        updateState { it.copy(isEventFromDatePickerVisible = false) }
    }

    override fun onClickEventToDate() {
        updateState { it.copy(isEventToDatePickerVisible = true) }
    }

    override fun onEventToDateSelected(date: LocalDate) {
        updateState { it.copy(eventToDateFilter = date, isEventToDatePickerVisible = false) }
        attendanceEventsPaginator.reset()
    }

    override fun onClearEventToDate() {
        updateState { it.copy(eventToDateFilter = null) }
        attendanceEventsPaginator.reset()
    }

    override fun onDismissEventToDatePicker() {
        updateState { it.copy(isEventToDatePickerVisible = false) }
    }

    override fun onToggleAttendanceEvent(event: ServiceEventSearchItem) {
        updateState { current ->
            val exists = current.selectedAttendanceEvents.any { it.id == event.id }
            val updated = if (exists) {
                current.selectedAttendanceEvents.filterNot { it.id == event.id }
            } else {
                current.selectedAttendanceEvents + AdminExamAttendanceEvent(
                    id = event.id,
                    serviceId = event.serviceId,
                    serviceName = event.serviceName,
                    name = event.name,
                    eventDate = event.eventDate,
                    startTime = event.startTime,
                    endTime = event.endTime
                )
            }
            current.copy(selectedAttendanceEvents = updated)
        }
    }

    override fun onRemoveAttendanceEvent(event: AdminExamAttendanceEvent) {
        updateState { current ->
            current.copy(selectedAttendanceEvents = current.selectedAttendanceEvents.filterNot { it.id == event.id })
        }
    }

    override fun onLoadMoreAttendanceEvents() {
        attendanceEventsPaginator.loadNextItems()
    }

    override fun onRetryAttendanceEvents() {
        attendanceEventsPaginator.reset()
    }

    override fun onClickSave() {
        val currentState = state.value
        if (currentState.isSaving) return
        val errorRes = currentState.firstValidationErrorResource()
        if (errorRes != null) {
            updateState { it.copy(showValidationErrors = true) }
            showSnackBar(
                title = UiText.StringRes(
                    if (examId != null) Res.string.failed_to_update_exam else Res.string.failed_to_create_exam
                ),
                message = UiText.StringRes(errorRes),
                isSuccess = false
            )
            return
        }

        val totalScore = currentState.parsedTotalScore() ?: return
        val startDate = currentState.startDate ?: return
        val startTime = currentState.startTime ?: return
        val endDate = currentState.endDate ?: return
        val endTime = currentState.endTime ?: return

        val isDirectGrade = currentState.examType == ExamType.DIRECT_GRADE
        val blueprintRules = mutableListOf<CreateBlueprintRuleParam>()
        val pinnedQuestions = mutableListOf<CreatePinnedQuestionParam>()

        if (!isDirectGrade) {
            currentState.structureItems.forEachIndexed { index, item ->
                val order = index + 1
                when (item) {
                    is BlueprintRuleItem -> blueprintRules.add(
                        CreateBlueprintRuleParam(
                            topicId = item.topic?.id,
                            lessonIds = item.selectedLessons.map { it.id },
                            questionType = item.questionType,
                            difficulty = item.difficulty,
                            questionCount = item.questionCount,
                            displayOrder = order
                        )
                    )

                    is PinnedQuestionItem -> pinnedQuestions.add(
                        CreatePinnedQuestionParam(
                            questionId = item.question.id,
                            displayOrder = order
                        )
                    )
                }
            }
        }

        val param = CreateExamParam(
            levelId = levelId,
            defaultTopicId = if (isDirectGrade) null else currentState.defaultTopic?.id,
            targetYearIds = currentState.selectedYears.map { it.id },
            title = currentState.title.trim(),
            description = currentState.description.trim().ifEmpty { null },
            totalScore = totalScore,
            shuffleQuestions = if (isDirectGrade) false else currentState.shuffleQuestions,
            showQuestionPoints = if (isDirectGrade) false else currentState.showQuestionPoints,
            startAt = LocalDateTime(startDate, startTime),
            endAt = LocalDateTime(endDate, endTime),
            blueprintRules = blueprintRules,
            pinnedQuestions = pinnedQuestions,
            blockedUserIds = if (isDirectGrade) emptyList() else currentState.blockedUsers.map { it.id },
            minAttendancePercentage = if (isDirectGrade) null else currentState.parsedMinAttendancePercentage(),
            attendanceEventIds = if (isDirectGrade) emptyList() else currentState.selectedAttendanceEvents.map { it.id },
            examType = currentState.examType,
            passingScore = currentState.parsedPassingScore(),
            durationMinutes = if (isDirectGrade) null else currentState.parsedDurationMinutes(),
            resourceUrl = if (isDirectGrade) null else currentState.resourceUrlText.trim().ifEmpty { null },
            resourceLabel = if (isDirectGrade || currentState.resourceUrlText.isBlank()) {
                null
            } else {
                currentState.resourceLabelText.trim().ifEmpty { null }
            }
        )

        updateState { it.copy(isSaving = true) }

        launch(
            block = {
                if (examId != null) {
                    examRepository.updateExam(examId, param)
                    snackBarManager.showSnackBar(
                        title = UiText.StringRes(Res.string.exam_updated_successfully),
                        isSuccess = true
                    )
                } else {
                    examRepository.createExam(param)
                    snackBarManager.showSnackBar(
                        title = UiText.StringRes(Res.string.exam_created_successfully),
                        isSuccess = true
                    )
                }
                popBackStack(EXAM_ADDED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isSaving = false) }
                showSnackBar(
                    title = UiText.StringRes(
                        if (examId != null) Res.string.failed_to_update_exam else Res.string.failed_to_create_exam
                    ),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private companion object {
        const val INITIAL_LOCAL_ID = 500
        const val PAGE_SIZE = 15
        const val SEARCH_DEBOUNCE_MS = 350L
    }
}
