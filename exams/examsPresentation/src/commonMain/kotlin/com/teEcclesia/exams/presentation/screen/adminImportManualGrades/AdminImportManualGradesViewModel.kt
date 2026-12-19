package com.teEcclesia.exams.presentation.screen.adminImportManualGrades

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.ExcelFileSaver
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.ManualGradeEntryParam
import com.teEcclesia.exams.domain.model.ManualGradingExportScope
import com.teEcclesia.exams.domain.model.ParsedManualGradeImportItem
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.domain.validation.DirectGradeValidator
import com.teEcclesia.exams.domain.validation.ExcelFileValidator
import com.teEcclesia.exams.presentation.screen.adminExamSubmissions.AdminExamSubmissionsViewModel.Companion.SUBMISSION_GRADED
import com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.toStringResource
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.shared.domain.model.toSafeByteArray
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.Job
import org.jetbrains.compose.resources.getString
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_export_manual_grading_sheet
import teecclesia.designsystem.generated.resources.failed_to_load_file
import teecclesia.designsystem.generated.resources.failed_to_preview_excel
import teecclesia.designsystem.generated.resources.failed_to_save_manual_grades
import teecclesia.designsystem.generated.resources.manual_grades_saved_successfully
import teecclesia.designsystem.generated.resources.manual_grading_sheet_exported_successfully

class AdminImportManualGradesViewModel(
    private val examId: Long,
    private val examTitle: String,
    private val examRepository: ExamRepository
) : BaseViewModel<AdminImportManualGradesUiState>(
    AdminImportManualGradesUiState(
        examId = examId,
        examTitle = examTitle
    )
),
    AdminImportManualGradesInteractionListener {

    private var downloadPdfJob: Job? = null

    override fun onClickBack() {
        popBackStack()
    }

    override fun onSelectExportScope(scope: ManualGradingExportScope) {
        updateState { it.copy(exportScope = scope) }
    }

    override fun onToggleHideStudentIdentity(hide: Boolean) {
        updateState { it.copy(hideStudentIdentity = hide) }
    }

    override fun onClickExportSheet() {
        if (state.value.isExportingSheet) return
        val scope = state.value.exportScope
        val hideIdentity = state.value.hideStudentIdentity
        updateState { it.copy(isExportingSheet = true) }
        launch(
            block = {
                val bytes = examRepository.exportManualGradingExcel(
                    examId = examId,
                    scope = scope,
                    hideStudentIdentity = hideIdentity
                )
                val suffix = if (hideIdentity) "manual-grading-anonymous" else "manual-grading"
                val saved = ExcelFileSaver.saveExcelFile(
                    suggestedName = ExcelFileSaver.buildSafeFileName(
                        title = examTitle,
                        fallback = "exam-$examId",
                        suffix = suffix
                    ),
                    bytes = bytes
                )
                updateState { it.copy(isExportingSheet = false) }
                if (saved) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.manual_grading_sheet_exported_successfully),
                        isSuccess = true
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isExportingSheet = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_export_manual_grading_sheet),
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

                val preview = examRepository.previewManualGradesExcelImport(
                    examId = examId,
                    fileBytes = bytes,
                    fileName = fileName
                )
                updateState {
                    it.copy(
                        isUploadingPreview = false,
                        preview = preview,
                        items = preview.items,
                        selectedFilter = ImportManualGradeFilter.ALL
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

    override fun onSelectFilter(filter: ImportManualGradeFilter) {
        updateState { it.copy(selectedFilter = filter) }
    }

    override fun onClickEditItem(item: ParsedManualGradeImportItem) {
        val answerId = item.answerId ?: return
        val maxPoints = item.maxPoints ?: return
        val scoreText = item.newEarnedPoints?.formatScore().orEmpty()
        updateState {
            it.copy(
                editingDraft = EditManualGradeDraft(
                    rowNumber = item.rowNumber,
                    answerId = answerId,
                    studentName = item.studentName,
                    studentCode = item.studentCode,
                    questionOrder = item.questionOrder,
                    maxPoints = maxPoints,
                    scoreInput = scoreText,
                    feedbackInput = item.newFeedback.orEmpty(),
                    validationError = DirectGradeValidator.validateScoreInput(
                        scoreInput = scoreText,
                        absent = false,
                        maxScore = maxPoints
                    )
                )
            )
        }
    }

    override fun onClickRemoveItem(item: ParsedManualGradeImportItem) {
        updateState { current ->
            val targetIndex = current.items.indexOfFirst { it === item }
                .takeIf { it >= 0 }
                ?: current.items.indexOfFirst { it == item }
            if (targetIndex < 0) {
                current
            } else {
                current.copy(items = current.items.filterIndexed { index, _ -> index != targetIndex })
            }
        }
    }

    override fun onClickExcludeInvalidRows() {
        updateState { current ->
            current.copy(
                items = current.items.filter(current::isRowValid),
                selectedFilter = ImportManualGradeFilter.ALL
            )
        }
    }

    override fun onDismissEditSheet() {
        updateState { it.copy(editingDraft = null) }
    }

    override fun onEditDraftScoreChange(value: String) {
        updateState { current ->
            val draft = current.editingDraft ?: return@updateState current
            current.copy(
                editingDraft = draft.copy(
                    scoreInput = value,
                    validationError = DirectGradeValidator.validateScoreInput(
                        scoreInput = value,
                        absent = false,
                        maxScore = draft.maxPoints
                    )
                )
            )
        }
    }

    override fun onEditDraftFeedbackChange(value: String) {
        updateState { current ->
            val draft = current.editingDraft ?: return@updateState current
            current.copy(editingDraft = draft.copy(feedbackInput = value))
        }
    }

    override fun onSaveEditSheet() {
        val draft = state.value.editingDraft ?: return
        val error = DirectGradeValidator.validateScoreInput(
            scoreInput = draft.scoreInput,
            absent = false,
            maxScore = draft.maxPoints
        )
        if (error != null) {
            updateState { it.copy(editingDraft = draft.copy(validationError = error)) }
            return
        }
        val parsedScore = draft.scoreInput.trim().toDoubleOrNull() ?: return

        updateState { current ->
            val updatedItems = current.items.map { item ->
                if (item.answerId == draft.answerId && item.rowNumber == draft.rowNumber) {
                    item.copy(
                        newEarnedPoints = parsedScore,
                        newFeedback = draft.feedbackInput.trim().ifEmpty { null },
                        valid = true,
                        errors = emptyList()
                    )
                } else {
                    item
                }
            }
            current.copy(
                items = updatedItems,
                editingDraft = null
            )
        }
    }

    override fun onClickSaveGrades() {
        val current = state.value
        if (!current.canSave) return

        val entries = current.items.mapNotNull { item ->
            val answerId = item.answerId ?: return@mapNotNull null
            val earnedPoints = item.newEarnedPoints ?: return@mapNotNull null
            ManualGradeEntryParam(
                answerId = answerId,
                earnedPoints = earnedPoints,
                feedback = item.newFeedback
            )
        }
        if (entries.isEmpty()) return

        updateState { it.copy(isSavingGrades = true) }
        launch(
            block = {
                val result = examRepository.confirmManualGradesExcelImport(
                    examId = examId,
                    grades = entries
                )
                updateState { it.copy(isSavingGrades = false) }
                showSnackBar(
                    title = UiText.DynamicString(
                        getString(
                            Res.string.manual_grades_saved_successfully,
                            result.gradedAnswersCount,
                            result.updatedAttemptsCount
                        )
                    ),
                    isSuccess = true
                )
                popBackStack(SUBMISSION_GRADED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isSavingGrades = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_manual_grades),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickOpenFile(url: String, mimeType: String?) {
        val isImage = mimeType?.startsWith("image/", ignoreCase = true) == true ||
            url.substringBefore('?').substringAfterLast('.', "").lowercase() in IMAGE_EXTENSIONS
        if (isImage) {
            updateState { it.copy(zoomImageUrl = url) }
        } else {
            downloadPdf(url)
        }
    }

    override fun onDismissZoomImage() {
        updateState { it.copy(zoomImageUrl = null) }
    }

    override fun onDismissPdfViewer() {
        downloadPdfJob?.cancel()
        downloadPdfJob = null
        updateState {
            it.copy(
                isPdfViewerVisible = false,
                pdfBytes = null,
                isLoadingPdf = false,
                isPdfError = false,
                activePdfUrl = null
            )
        }
    }

    override fun onRetryLoadPdf() {
        val url = state.value.activePdfUrl ?: return
        downloadPdf(url)
    }

    override fun onAudioPlaybackError(throwable: Throwable) {
        showSnackBar(
            title = UiText.StringRes(Res.string.failed_to_load_file),
            message = getLocalizedErrorMessage(throwable),
            isSuccess = false
        )
    }

    private fun downloadPdf(url: String) {
        downloadPdfJob?.cancel()
        updateState {
            it.copy(
                isPdfViewerVisible = true,
                activePdfUrl = url,
                pdfBytes = null,
                isLoadingPdf = true,
                isPdfError = false
            )
        }
        downloadPdfJob = launch(
            block = {
                val bytes = examRepository.downloadFileBytes(url)
                updateState {
                    it.copy(
                        pdfBytes = bytes.toSafeByteArray(),
                        isLoadingPdf = false,
                        isPdfError = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoadingPdf = false, isPdfError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_file),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private companion object {
        val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif")
    }
}
