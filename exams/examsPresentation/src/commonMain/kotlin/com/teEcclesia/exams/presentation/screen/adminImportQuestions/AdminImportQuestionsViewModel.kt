package com.teEcclesia.exams.presentation.screen.adminImportQuestions

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.ConfirmImportQuestionItemParam
import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionAcceptedAnswerParam
import com.teEcclesia.exams.domain.model.SaveBankQuestionOptionParam
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.domain.validation.ExcelFileValidator
import com.teEcclesia.exams.domain.validation.ImportQuestionValidator
import com.teEcclesia.designsystem.utils.ExcelFileSaver
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import org.jetbrains.compose.resources.getString
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_confirm_import
import teecclesia.designsystem.generated.resources.failed_to_download_template
import teecclesia.designsystem.generated.resources.failed_to_preview_excel
import teecclesia.designsystem.generated.resources.questions_imported_successfully
import teecclesia.designsystem.generated.resources.template_downloaded_successfully

class AdminImportQuestionsViewModel(
    private val levelId: Long,
    private val levelName: String,
    private val examRepository: ExamRepository
) : BaseViewModel<AdminImportQuestionsUiState>(
    AdminImportQuestionsUiState(levelId = levelId, levelName = levelName)
),
    AdminImportQuestionsInteractionListener {

    override fun onClickBack() {
        popBackStack()
    }

    override fun onClickDownloadTemplate() {
        if (state.value.isDownloadingTemplate) return
        updateState { it.copy(isDownloadingTemplate = true) }
        launch(
            block = {
                val bytes = examRepository.downloadQuestionImportTemplate(levelId)
                val saved = ExcelFileSaver.saveExcelFile(
                    suggestedName = ExcelFileSaver.buildSafeFileName(
                        title = levelName,
                        fallback = "level-$levelId",
                        suffix = "question-bank-template"
                    ),
                    bytes = bytes
                )
                updateState { it.copy(isDownloadingTemplate = false) }
                if (saved) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.template_downloaded_successfully),
                        isSuccess = true
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isDownloadingTemplate = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_download_template),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickSelectExcelFile() {
        if (state.value.isUploadingPreview) return
        launch(
            block = {
                val file = FileKit.openFilePicker(
                    type = FileKitType.File(extensions = listOf("xlsx")),
                    mode = FileKitMode.Single
                ) ?: return@launch

                val fileName = file.name
                val nameError = ExcelFileValidator.validate(fileName = fileName, fileSizeBytes = 1L)
                if (nameError != null) {
                    updateState {
                        it.copy(
                            selectedFileName = fileName,
                            fileValidationError = nameError
                        )
                    }
                    showSnackBar(
                        title = UiText.StringRes(nameError.toStringResource()),
                        isSuccess = false
                    )
                    return@launch
                }

                val bytes = file.readBytes()
                val sizeError = ExcelFileValidator.validate(
                    fileName = fileName,
                    fileSizeBytes = bytes.size.toLong()
                )
                if (sizeError != null) {
                    updateState {
                        it.copy(
                            selectedFileName = fileName,
                            fileValidationError = sizeError
                        )
                    }
                    showSnackBar(
                        title = UiText.StringRes(sizeError.toStringResource()),
                        isSuccess = false
                    )
                    return@launch
                }

                updateState {
                    it.copy(
                        selectedFileName = fileName,
                        fileValidationError = null,
                        isUploadingPreview = true
                    )
                }

                val preview = examRepository.previewQuestionExcelImport(
                    levelId = levelId,
                    fileBytes = bytes,
                    fileName = fileName
                )
                updateState {
                    it.copy(
                        isUploadingPreview = false,
                        preview = preview,
                        items = preview.items,
                        selectedFilter = ImportQuestionFilter.ALL
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isUploadingPreview = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_preview_excel),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onSelectFilter(filter: ImportQuestionFilter) {
        updateState { it.copy(selectedFilter = filter) }
    }

    override fun onToggleNewTopicsExpanded() {
        updateState { it.copy(isNewTopicsExpanded = !it.isNewTopicsExpanded) }
    }

    override fun onClickEditItem(item: ParsedImportQuestionItem) {
        val errors = ImportQuestionValidator.validate(item)
        updateState {
            it.copy(editingDraft = EditImportQuestionDraft.fromParsedItem(item, errors))
        }
    }

    override fun onClickRemoveItem(item: ParsedImportQuestionItem) {
        updateState { current ->
            current.copy(items = current.items.filterNot { it.rowNumber == item.rowNumber })
        }
    }

    override fun onClickExcludeInvalidRows() {
        updateState { current ->
            current.copy(
                items = current.items.filter { it.valid },
                selectedFilter = ImportQuestionFilter.ALL
            )
        }
    }

    override fun onClickConfirmImport() {
        val current = state.value
        if (!current.canConfirm) return

        val confirmItems = current.items.mapNotNull { item ->
            val questionType = item.questionType ?: return@mapNotNull null
            val difficulty = item.difficulty ?: return@mapNotNull null
            ConfirmImportQuestionItemParam(
                topicId = item.topicId,
                topicName = item.topicName,
                lessonId = item.lessonId,
                lessonNumber = item.lessonNumber,
                lessonTitle = item.lessonTitle,
                questionType = questionType,
                difficulty = difficulty,
                questionText = item.questionText,
                basePoints = item.basePoints,
                hint = item.hint,
                imageUrl = null,
                isAutoGraded = item.isAutoGraded,
                shuffleOptions = item.shuffleOptions,
                allowPartialCredit = item.allowPartialCredit,
                correctBoolean = item.correctBoolean,
                caseSensitive = item.caseSensitive,
                normalizeArabic = item.normalizeArabic,
                normalizeCopticDiacritics = item.normalizeCopticDiacritics,
                allowedFileTypes = item.allowedFileTypes,
                maxAudioDurationSeconds = item.maxAudioDurationSeconds,
                options = item.options,
                acceptedAnswers = item.acceptedAnswers
            )
        }

        if (confirmItems.size != current.items.size) return

        updateState { it.copy(isConfirmingImport = true) }
        launch(
            block = {
                val result = examRepository.confirmQuestionExcelImport(
                    levelId = levelId,
                    items = confirmItems
                )
                updateState { it.copy(isConfirmingImport = false) }
                showSnackBar(
                    title = UiText.DynamicString(
                        getString(Res.string.questions_imported_successfully, result.importedCount)
                    ),
                    isSuccess = true
                )
                popBackStack(QUESTIONS_IMPORTED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isConfirmingImport = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_confirm_import),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissEditSheet() {
        updateState { it.copy(editingDraft = null) }
    }

    override fun onSaveEditSheet() {
        val draft = state.value.editingDraft ?: return
        if (draft.validationErrors.isNotEmpty()) return

        updateState { current ->
            val updatedItems = current.items.map { existing ->
                if (existing.rowNumber == draft.rowNumber) {
                    draft.toParsedItem(warnings = existing.warnings)
                } else {
                    existing
                }
            }
            current.copy(items = updatedItems, editingDraft = null)
        }
    }

    private fun updateDraft(transform: (EditImportQuestionDraft) -> EditImportQuestionDraft) {
        updateState { current ->
            val draft = current.editingDraft ?: return@updateState current
            val updated = transform(draft)
            val errors = ImportQuestionValidator.validate(updated.toParsedItem())
            current.copy(editingDraft = updated.copy(validationErrors = errors))
        }
    }

    override fun onEditDraftTopicNameChange(value: String) {
        updateDraft { it.copy(topicName = value, topicId = null) }
    }

    override fun onEditDraftLessonNumberChange(value: String) {
        updateDraft { it.copy(lessonNumberText = value, lessonId = null) }
    }

    override fun onEditDraftLessonTitleChange(value: String) {
        updateDraft { it.copy(lessonTitle = value) }
    }

    override fun onEditDraftQuestionTypeChange(type: QuestionType) {
        updateDraft { it.copy(questionType = type) }
    }

    override fun onEditDraftDifficultyChange(difficulty: QuestionDifficulty) {
        updateDraft { it.copy(difficulty = difficulty) }
    }

    override fun onEditDraftQuestionTextChange(value: String) {
        updateDraft { it.copy(questionText = value) }
    }

    override fun onEditDraftBasePointsChange(value: String) {
        updateDraft { it.copy(basePointsText = value) }
    }

    override fun onEditDraftHintChange(value: String) {
        updateDraft { it.copy(hint = value) }
    }

    override fun onEditDraftCorrectBooleanChange(value: Boolean) {
        updateDraft { it.copy(correctBoolean = value) }
    }

    override fun onEditDraftAutoGradedChange(value: Boolean) {
        updateDraft { it.copy(isAutoGraded = value) }
    }

    override fun onEditDraftAllowedFileTypesChange(value: String) {
        updateDraft { it.copy(allowedFileTypes = value) }
    }

    override fun onEditDraftMaxAudioDurationChange(value: String) {
        updateDraft { it.copy(maxAudioDurationText = value) }
    }

    override fun onEditDraftOptionTextChange(index: Int, text: String) {
        updateDraft { draft ->
            val updatedOptions = draft.options.mapIndexed { idx, opt ->
                if (idx == index) opt.copy(optionText = text) else opt
            }
            draft.copy(options = updatedOptions)
        }
    }

    override fun onEditDraftOptionMatchTextChange(index: Int, matchText: String) {
        updateDraft { draft ->
            val updatedOptions = draft.options.mapIndexed { idx, opt ->
                if (idx == index) opt.copy(matchText = matchText) else opt
            }
            draft.copy(options = updatedOptions)
        }
    }

    override fun onEditDraftOptionCorrectToggle(index: Int) {
        updateDraft { draft ->
            val isSingle = draft.questionType == QuestionType.MULTIPLE_CHOICE_SINGLE
            val updatedOptions = draft.options.mapIndexed { idx, opt ->
                if (isSingle) {
                    opt.copy(isCorrect = idx == index)
                } else if (idx == index) {
                    opt.copy(isCorrect = !opt.isCorrect)
                } else {
                    opt
                }
            }
            draft.copy(options = updatedOptions)
        }
    }

    override fun onEditDraftAddOption() {
        updateDraft { draft ->
            val nextOrder = draft.options.size + 1
            val newOption = SaveBankQuestionOptionParam(
                optionText = "",
                imageUrl = null,
                matchText = if (draft.questionType == QuestionType.MATCHING) "" else null,
                displayOrder = nextOrder,
                correctOrder = if (draft.questionType == QuestionType.ORDERING) nextOrder else null,
                isCorrect = false
            )
            draft.copy(options = draft.options + newOption)
        }
    }

    override fun onEditDraftRemoveOption(index: Int) {
        updateDraft { draft ->
            val updated = draft.options
                .filterIndexed { idx, _ -> idx != index }
                .mapIndexed { idx, opt ->
                    opt.copy(
                        displayOrder = idx + 1,
                        correctOrder = if (draft.questionType == QuestionType.ORDERING) idx + 1 else opt.correctOrder
                    )
                }
            draft.copy(options = updated)
        }
    }

    override fun onEditDraftAcceptedAnswerChange(index: Int, text: String) {
        updateDraft { draft ->
            val updated = draft.acceptedAnswers.mapIndexed { idx, ans ->
                if (idx == index) ans.copy(acceptedText = text) else ans
            }
            draft.copy(acceptedAnswers = updated)
        }
    }

    override fun onEditDraftAddAcceptedAnswer() {
        updateDraft { draft ->
            val nextBlankIndex = if (draft.questionType == QuestionType.FILL_IN_THE_BLANK) {
                (draft.acceptedAnswers.maxOfOrNull { it.blankIndex } ?: 0) + 1
            } else {
                1
            }
            draft.copy(
                acceptedAnswers = draft.acceptedAnswers + SaveBankQuestionAcceptedAnswerParam(
                    blankIndex = nextBlankIndex,
                    acceptedText = ""
                )
            )
        }
    }

    override fun onEditDraftRemoveAcceptedAnswer(index: Int) {
        updateDraft { draft ->
            draft.copy(acceptedAnswers = draft.acceptedAnswers.filterIndexed { idx, _ -> idx != index })
        }
    }

    companion object {
        const val QUESTIONS_IMPORTED = "questions_imported"
    }
}
