package com.teEcclesia.exams.presentation.screen.addEditBankQuestion

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.designsystem.components.copticKeyboard.appendCopticText
import com.teEcclesia.designsystem.components.copticKeyboard.backspaceCopticText
import com.teEcclesia.exams.domain.model.AdminBankQuestionDetail
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionAcceptedAnswerParam
import com.teEcclesia.exams.domain.model.SaveBankQuestionOptionParam
import com.teEcclesia.exams.domain.model.SaveBankQuestionParam
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.screen.adminLevelExams.AdminLevelExamsViewModel.Companion.BANK_QUESTION_SAVED
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.isAlwaysAutoGraded
import com.teEcclesia.exams.presentation.shared.mapper.mimeTypeFromFileName
import com.teEcclesia.exams.presentation.shared.mapper.supportsAutoGradeToggle
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_bank_questions
import teecclesia.designsystem.generated.resources.failed_to_save_question
import teecclesia.designsystem.generated.resources.failed_to_upload_media
import teecclesia.designsystem.generated.resources.question_saved_successfully

class AddEditBankQuestionViewModel(
    private val levelId: Long,
    levelName: String,
    private val questionId: Long?,
    private val examRepository: ExamRepository
) : BaseViewModel<AddEditBankQuestionUiState>(
    AddEditBankQuestionUiState(
        levelId = levelId,
        levelName = levelName,
        questionId = questionId
    )
),
    AddEditBankQuestionInteractionListener {

    private var nextLocalId = INITIAL_LOCAL_ID

    init {
        loadInitialData()
    }

    private fun nextId(): Int {
        nextLocalId += 1
        return nextLocalId
    }

    private fun loadInitialData() {
        updateState { it.copy(isLoading = questionId != null, isError = false) }
        launch(
            block = {
                val topics = examRepository.getTopics(levelId)
                if (questionId == null) {
                    updateState { it.copy(topics = topics, isLoading = false, isError = false) }
                } else {
                    val detail = examRepository.getBankQuestionDetail(questionId)
                    updateState { applyLoadedDetail(it, topics, detail) }
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoading = false, isError = questionId != null) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_bank_questions),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun applyLoadedDetail(
        current: AddEditBankQuestionUiState,
        topics: List<QuestionTopic>,
        detail: AdminBankQuestionDetail
    ): AddEditBankQuestionUiState {
        val matchedTopic = topics.firstOrNull { it.id == detail.topicId }
            ?: detail.topicId?.let { topicId ->
                QuestionTopic(
                    id = topicId,
                    levelId = detail.levelId,
                    name = detail.topicName.orEmpty(),
                    lessons = emptyList()
                )
            }
        val matchedLesson = matchedTopic?.lessons?.firstOrNull { it.id == detail.lessonId }
            ?: detail.lessonId?.let { lessonId ->
                detail.topicId?.let { topicId ->
                    QuestionTopicLesson(
                        id = lessonId,
                        topicId = topicId,
                        lessonNumber = detail.lessonNumber ?: 0,
                        title = detail.lessonTitle
                    )
                }
            }
        val optionDrafts = detail.options
            .sortedBy { it.displayOrder }
            .map { option ->
                BankOptionDraft(
                    localId = nextId(),
                    text = option.optionText,
                    matchText = option.matchText.orEmpty(),
                    isCorrect = option.isCorrect
                )
            }
            .ifEmpty { defaultInitialOptions() }
        val answerDrafts = detail.acceptedAnswers
            .map { accepted ->
                BankAcceptedAnswerDraft(
                    localId = nextId(),
                    blankIndex = accepted.blankIndex,
                    text = accepted.acceptedText
                )
            }
            .ifEmpty { defaultInitialAcceptedAnswers() }

        return current.copy(
            isLoading = false,
            isError = false,
            topics = topics,
            selectedTopic = matchedTopic,
            selectedLesson = matchedLesson,
            questionType = detail.questionType,
            difficulty = detail.difficulty,
            questionText = detail.questionText,
            basePointsText = detail.basePoints.formatScore(),
            showHintField = !detail.hint.isNullOrBlank(),
            hint = detail.hint.orEmpty(),
            imagePath = detail.imagePath,
            imageUrl = detail.imageUrl,
            isAutoGraded = detail.isAutoGraded,
            shuffleOptions = detail.shuffleOptions,
            allowPartialCredit = detail.allowPartialCredit,
            correctBoolean = detail.correctBoolean ?: true,
            caseSensitive = detail.caseSensitive,
            normalizeArabic = detail.normalizeArabic,
            normalizeCopticDiacritics = detail.normalizeCopticDiacritics,
            allowedFileType = AllowedFileTypeOption.fromBackendValue(detail.allowedFileTypes),
            maxAudioDurationSeconds = detail.maxAudioDurationSeconds ?: DEFAULT_AUDIO_SECONDS,
            options = optionDrafts,
            acceptedAnswers = answerDrafts
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onReload() {
        loadInitialData()
    }

    override fun onClickSelectQuestionType() {
        updateState { it.copy(isTypePickerVisible = true) }
    }

    override fun onSelectQuestionType(type: QuestionType) {
        updateState { current ->
            val defaultAuto = type.isAlwaysAutoGraded() || type.supportsAutoGradeToggle()
            val ensuredOptions = if (current.options.size < 2) defaultInitialOptions() else current.options
            val updatedOptions = if (
                type == QuestionType.MULTIPLE_CHOICE_SINGLE &&
                ensuredOptions.count { it.isCorrect } != 1
            ) {
                ensuredOptions.mapIndexed { idx, opt -> opt.copy(isCorrect = idx == 0) }
            } else {
                ensuredOptions
            }
            current.copy(
                questionType = type,
                isAutoGraded = defaultAuto,
                options = updatedOptions,
                acceptedAnswers = current.acceptedAnswers.ifEmpty { defaultInitialAcceptedAnswers() },
                isTypePickerVisible = false,
                activeCopticTarget = BankQuestionCopticTarget.QuestionText
            )
        }
    }

    override fun onDismissQuestionTypeSheet() {
        updateState { it.copy(isTypePickerVisible = false) }
    }

    override fun onClickSelectTopic() {
        updateState { it.copy(isTopicPickerVisible = true) }
    }

    override fun onSelectTopic(topic: QuestionTopic?) {
        updateState { current ->
            val nextLesson = if (current.selectedTopic?.id == topic?.id) current.selectedLesson else null
            current.copy(
                selectedTopic = topic,
                selectedLesson = nextLesson,
                isTopicPickerVisible = false
            )
        }
    }

    override fun onDismissTopicSheet() {
        updateState { it.copy(isTopicPickerVisible = false) }
    }

    override fun onClickSelectLesson() {
        updateState { it.copy(isLessonPickerVisible = true) }
    }

    override fun onSelectLesson(lesson: QuestionTopicLesson?) {
        updateState { it.copy(selectedLesson = lesson, isLessonPickerVisible = false) }
    }

    override fun onDismissLessonSheet() {
        updateState { it.copy(isLessonPickerVisible = false) }
    }

    override fun onSelectDifficulty(difficulty: QuestionDifficulty) {
        updateState { it.copy(difficulty = difficulty) }
    }

    override fun onQuestionTextChange(text: String) {
        updateState { it.copy(questionText = text) }
    }

    override fun onInsertBlank() {
        updateState { current ->
            val existingIndices = current.detectedBlankIndices()
            val nextIndex = (existingIndices.maxOrNull() ?: 0) + 1
            val spacer = if (current.questionText.isNotEmpty() && !current.questionText.endsWith(" ")) {
                " "
            } else {
                ""
            }
            val updatedText = "${current.questionText}$spacer{{$nextIndex}} "
            val hasDraftForIndex = current.acceptedAnswers.any { it.blankIndex == nextIndex }
            val updatedAccepted = if (hasDraftForIndex) {
                current.acceptedAnswers
            } else {
                current.acceptedAnswers + BankAcceptedAnswerDraft(
                    localId = nextId(),
                    blankIndex = nextIndex,
                    text = ""
                )
            }
            current.copy(
                questionText = updatedText,
                acceptedAnswers = updatedAccepted
            )
        }
    }

    override fun onBasePointsChange(pointsText: String) {
        val filtered = pointsText.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            updateState { it.copy(basePointsText = filtered) }
        }
    }

    override fun onToggleHintField() {
        updateState { current ->
            val nextShow = !current.showHintField
            current.copy(
                showHintField = nextShow,
                hint = if (nextShow) current.hint else "",
                activeCopticTarget = if (!nextShow && current.activeCopticTarget == BankQuestionCopticTarget.Hint) {
                    BankQuestionCopticTarget.QuestionText
                } else {
                    current.activeCopticTarget
                }
            )
        }
    }

    override fun onHintChange(hint: String) {
        updateState { it.copy(hint = hint) }
    }

    override fun onClickAddHelperImage() {
        if (state.value.isUploadingImage) return
        launch(
            block = {
                val file = FileKit.openFilePicker(
                    type = FileKitType.Image,
                    mode = FileKitMode.Single
                ) ?: return@launch
                updateState { it.copy(isUploadingImage = true) }
                val bytes = file.readBytes()
                val upload = examRepository.uploadQuestionMedia(
                    bytes = bytes,
                    fileName = file.name,
                    mimeType = mimeTypeFromFileName(file.name)
                )
                updateState {
                    it.copy(
                        imagePath = upload.relativePath,
                        imageUrl = upload.publicUrl,
                        isUploadingImage = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isUploadingImage = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_media),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onRemoveHelperImage() {
        updateState { it.copy(imagePath = null, imageUrl = null) }
    }

    override fun onClickZoomImage(url: String) {
        updateState { it.copy(zoomImageUrl = url) }
    }

    override fun onDismissZoomImage() {
        updateState { it.copy(zoomImageUrl = null) }
    }

    override fun onAddOption() {
        updateState { current ->
            current.copy(
                options = current.options + BankOptionDraft(
                    localId = nextId(),
                    text = "",
                    matchText = "",
                    isCorrect = false
                )
            )
        }
    }

    override fun onOptionTextChange(localId: Int, text: String) {
        updateState { current ->
            current.copy(
                options = current.options.map { option ->
                    if (option.localId == localId) option.copy(text = text) else option
                }
            )
        }
    }

    override fun onOptionMatchTextChange(localId: Int, matchText: String) {
        updateState { current ->
            current.copy(
                options = current.options.map { option ->
                    if (option.localId == localId) option.copy(matchText = matchText) else option
                }
            )
        }
    }

    override fun onSelectSingleCorrectOption(localId: Int) {
        updateState { current ->
            current.copy(
                options = current.options.map { option ->
                    option.copy(isCorrect = option.localId == localId)
                }
            )
        }
    }

    override fun onToggleMultiCorrectOption(localId: Int) {
        updateState { current ->
            current.copy(
                options = current.options.map { option ->
                    if (option.localId == localId) {
                        option.copy(isCorrect = !option.isCorrect)
                    } else {
                        option
                    }
                }
            )
        }
    }

    override fun onMoveOptionUp(localId: Int) {
        moveOption(localId = localId, delta = -1)
    }

    override fun onMoveOptionDown(localId: Int) {
        moveOption(localId = localId, delta = 1)
    }

    override fun onMoveOption(fromIndex: Int, toIndex: Int) {
        updateState { current ->
            if (fromIndex !in current.options.indices ||
                toIndex !in current.options.indices ||
                fromIndex == toIndex
            ) {
                return@updateState current
            }
            val mutable = current.options.toMutableList()
            val moved = mutable.removeAt(fromIndex)
            mutable.add(toIndex, moved)
            current.copy(options = mutable)
        }
    }

    private fun moveOption(localId: Int, delta: Int) {
        updateState { current ->
            val index = current.options.indexOfFirst { it.localId == localId }
            val targetIndex = index + delta
            if (index !in current.options.indices || targetIndex !in current.options.indices) {
                return@updateState current
            }
            val mutable = current.options.toMutableList()
            val moved = mutable.removeAt(index)
            mutable.add(targetIndex, moved)
            current.copy(options = mutable)
        }
    }

    override fun onDeleteOption(localId: Int) {
        updateState { current ->
            if (current.options.size <= 2) return@updateState current
            val remaining = current.options.filterNot { it.localId == localId }
            val fixed = if (
                current.questionType == QuestionType.MULTIPLE_CHOICE_SINGLE &&
                remaining.none { it.isCorrect } &&
                remaining.isNotEmpty()
            ) {
                remaining.mapIndexed { idx, opt -> opt.copy(isCorrect = idx == 0) }
            } else {
                remaining
            }
            val clearedTarget = when (val target = current.activeCopticTarget) {
                is BankQuestionCopticTarget.OptionText -> if (target.localId == localId) null else target
                is BankQuestionCopticTarget.OptionMatchText -> if (target.localId == localId) null else target
                else -> target
            }
            current.copy(options = fixed, activeCopticTarget = clearedTarget)
        }
    }

    override fun onShuffleOptionsChange(shuffle: Boolean) {
        updateState { it.copy(shuffleOptions = shuffle) }
    }

    override fun onAllowPartialCreditChange(allow: Boolean) {
        updateState { it.copy(allowPartialCredit = allow) }
    }

    override fun onCorrectBooleanChange(value: Boolean) {
        updateState { it.copy(correctBoolean = value) }
    }

    override fun onIsAutoGradedChange(autoGraded: Boolean) {
        updateState { it.copy(isAutoGraded = autoGraded) }
    }

    override fun onNormalizeArabicChange(normalize: Boolean) {
        updateState { it.copy(normalizeArabic = normalize) }
    }

    override fun onNormalizeCopticDiacriticsChange(normalize: Boolean) {
        updateState { it.copy(normalizeCopticDiacritics = normalize) }
    }

    override fun onCaseSensitiveChange(caseSensitive: Boolean) {
        updateState { it.copy(caseSensitive = caseSensitive) }
    }

    override fun onAddAcceptedAnswer(blankIndex: Int) {
        updateState { current ->
            current.copy(
                acceptedAnswers = current.acceptedAnswers + BankAcceptedAnswerDraft(
                    localId = nextId(),
                    blankIndex = blankIndex,
                    text = ""
                )
            )
        }
    }

    override fun onAcceptedAnswerTextChange(localId: Int, text: String) {
        updateState { current ->
            current.copy(
                acceptedAnswers = current.acceptedAnswers.map { draft ->
                    if (draft.localId == localId) draft.copy(text = text) else draft
                }
            )
        }
    }

    override fun onDeleteAcceptedAnswer(localId: Int) {
        updateState { current ->
            val target = current.acceptedAnswers.firstOrNull { it.localId == localId }
                ?: return@updateState current
            val countForBlank = current.acceptedAnswers.count { it.blankIndex == target.blankIndex }
            if (countForBlank <= 1) return@updateState current
            val clearedTarget = if (current.activeCopticTarget == BankQuestionCopticTarget.AcceptedAnswer(localId)) {
                null
            } else {
                current.activeCopticTarget
            }
            current.copy(
                acceptedAnswers = current.acceptedAnswers.filterNot { it.localId == localId },
                activeCopticTarget = clearedTarget
            )
        }
    }

    override fun onSelectAllowedFileType(option: AllowedFileTypeOption) {
        updateState { it.copy(allowedFileType = option) }
    }

    override fun onSelectMaxAudioDuration(seconds: Int) {
        updateState { it.copy(maxAudioDurationSeconds = seconds) }
    }

    override fun onToggleCopticKeyboardMode() {
        updateState { current ->
            val enable = !current.isCopticKeyboardEnabled
            val target = if (enable) {
                current.activeCopticTarget ?: BankQuestionCopticTarget.QuestionText
            } else {
                current.activeCopticTarget
            }
            current.copy(
                isCopticKeyboardEnabled = enable,
                activeCopticTarget = target
            )
        }
    }

    override fun onFocusCopticTarget(target: BankQuestionCopticTarget) {
        updateState { it.copy(activeCopticTarget = target) }
    }

    override fun onCopticCharacterInput(character: String) {
        applyCopticEdit { text, maxChars -> appendCopticText(text, character, maxChars) }
    }

    override fun onCopticBackspace() {
        applyCopticEdit { text, _ -> backspaceCopticText(text) }
    }

    override fun onDismissCopticKeyboard() {
        updateState { it.copy(isCopticKeyboardEnabled = false) }
    }

    private fun applyCopticEdit(transform: (String, Int) -> String) {
        val current = state.value
        when (val target = current.activeCopticTarget) {
            BankQuestionCopticTarget.QuestionText -> {
                onQuestionTextChange(transform(current.questionText, MAX_MULTILINE_CHARS))
            }

            BankQuestionCopticTarget.Hint -> {
                onHintChange(transform(current.hint, MAX_MULTILINE_CHARS))
            }

            is BankQuestionCopticTarget.AcceptedAnswer -> {
                val existing = current.acceptedAnswers
                    .firstOrNull { it.localId == target.localId }
                    ?.text
                    .orEmpty()
                onAcceptedAnswerTextChange(target.localId, transform(existing, MAX_SINGLE_LINE_CHARS))
            }

            is BankQuestionCopticTarget.OptionText -> {
                val existing = current.options
                    .firstOrNull { it.localId == target.localId }
                    ?.text
                    .orEmpty()
                onOptionTextChange(target.localId, transform(existing, MAX_SINGLE_LINE_CHARS))
            }

            is BankQuestionCopticTarget.OptionMatchText -> {
                val existing = current.options
                    .firstOrNull { it.localId == target.localId }
                    ?.matchText
                    .orEmpty()
                onOptionMatchTextChange(target.localId, transform(existing, MAX_SINGLE_LINE_CHARS))
            }

            null -> Unit
        }
    }

    override fun onClickSave() {
        val current = state.value
        val points = current.parsedBasePoints() ?: return
        if (!current.isSaveEnabled()) return

        val param = buildSaveParam(current, points)
        updateState { it.copy(isSaving = true) }

        launch(
            block = {
                if (questionId == null) {
                    examRepository.createBankQuestion(levelId, param)
                } else {
                    examRepository.updateBankQuestion(questionId, param)
                }
                snackBarManager.showSnackBar(
                    title = UiText.StringRes(Res.string.question_saved_successfully),
                    isSuccess = true
                )
                popBackStack(BANK_QUESTION_SAVED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isSaving = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_question),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun buildSaveParam(
        current: AddEditBankQuestionUiState,
        points: Double
    ): SaveBankQuestionParam {
        val optionParams = when (current.questionType) {
            QuestionType.MULTIPLE_CHOICE_SINGLE,
            QuestionType.MULTIPLE_CHOICE_MULTI -> {
                current.options.mapIndexed { index, option ->
                    SaveBankQuestionOptionParam(
                        optionText = option.text.trim(),
                        imageUrl = null,
                        matchText = null,
                        displayOrder = index + 1,
                        correctOrder = null,
                        isCorrect = option.isCorrect
                    )
                }
            }

            QuestionType.MATCHING -> {
                current.options.mapIndexed { index, option ->
                    SaveBankQuestionOptionParam(
                        optionText = option.text.trim(),
                        imageUrl = null,
                        matchText = option.matchText.trim(),
                        displayOrder = index + 1,
                        correctOrder = null,
                        isCorrect = false
                    )
                }
            }

            QuestionType.ORDERING -> {
                current.options.mapIndexed { index, option ->
                    SaveBankQuestionOptionParam(
                        optionText = option.text.trim(),
                        imageUrl = null,
                        matchText = null,
                        displayOrder = index + 1,
                        correctOrder = index + 1,
                        isCorrect = false
                    )
                }
            }

            else -> emptyList()
        }

        val acceptedParams = when (current.questionType) {
            QuestionType.SHORT_ANSWER -> {
                if (!current.isAutoGraded) {
                    emptyList()
                } else {
                    current.acceptedAnswers
                        .filter { it.text.isNotBlank() }
                        .map { SaveBankQuestionAcceptedAnswerParam(blankIndex = 1, acceptedText = it.text.trim()) }
                }
            }

            QuestionType.FILL_IN_THE_BLANK -> {
                if (!current.isAutoGraded) {
                    emptyList()
                } else {
                    val validBlanks = current.detectedBlankIndices().toSet()
                    current.acceptedAnswers
                        .filter { it.blankIndex in validBlanks && it.text.isNotBlank() }
                        .map {
                            SaveBankQuestionAcceptedAnswerParam(
                                blankIndex = it.blankIndex,
                                acceptedText = it.text.trim()
                            )
                        }
                }
            }

            else -> emptyList()
        }

        return SaveBankQuestionParam(
            topicId = current.selectedTopic?.id,
            lessonId = current.selectedLesson?.id,
            questionType = current.questionType,
            difficulty = current.difficulty,
            questionText = current.questionText.trim(),
            basePoints = points,
            hint = if (current.showHintField) current.hint.trim().ifEmpty { null } else null,
            imageUrl = current.imagePath?.ifEmpty { null },
            isAutoGraded = current.questionType.isAlwaysAutoGraded() ||
                (current.questionType.supportsAutoGradeToggle() && current.isAutoGraded),
            shuffleOptions = current.shuffleOptions,
            allowPartialCredit = current.allowPartialCredit,
            correctBoolean = if (current.questionType == QuestionType.TRUE_FALSE) {
                current.correctBoolean
            } else {
                null
            },
            caseSensitive = current.caseSensitive,
            normalizeArabic = current.normalizeArabic,
            normalizeCopticDiacritics = current.normalizeCopticDiacritics,
            allowedFileTypes = if (current.questionType == QuestionType.FILE_UPLOAD) {
                current.allowedFileType.backendValue
            } else {
                null
            },
            maxAudioDurationSeconds = if (current.questionType == QuestionType.AUDIO_RECORDING) {
                current.maxAudioDurationSeconds
            } else {
                null
            },
            options = optionParams,
            acceptedAnswers = acceptedParams
        )
    }

    private companion object {
        const val INITIAL_LOCAL_ID = 100
        const val DEFAULT_AUDIO_SECONDS = 120
        const val MAX_SINGLE_LINE_CHARS = 150
        const val MAX_MULTILINE_CHARS = 1000
    }
}
