package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.DirectGradeEntryParam
import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.domain.validation.DirectGradeValidator
import com.teEcclesia.exams.domain.validation.ExcelFileValidator
import com.teEcclesia.designsystem.utils.ExcelFileSaver
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import org.jetbrains.compose.resources.getString
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.direct_grades_saved_successfully
import teecclesia.designsystem.generated.resources.failed_to_download_template
import teecclesia.designsystem.generated.resources.failed_to_preview_excel
import teecclesia.designsystem.generated.resources.failed_to_save_direct_grades
import teecclesia.designsystem.generated.resources.template_downloaded_successfully

class AdminImportDirectGradesViewModel(
    private val examId: Long,
    private val examTitle: String,
    private val maxScore: Double,
    private val examRepository: ExamRepository
) : BaseViewModel<AdminImportDirectGradesUiState>(
    AdminImportDirectGradesUiState(
        examId = examId,
        examTitle = examTitle,
        maxScore = maxScore
    )
),
    AdminImportDirectGradesInteractionListener {

    override fun onClickBack() {
        popBackStack()
    }

    override fun onClickDownloadTemplate() {
        if (state.value.isDownloadingTemplate) return
        updateState { it.copy(isDownloadingTemplate = true) }
        launch(
            block = {
                val bytes = examRepository.downloadDirectGradesImportTemplate(examId)
                val saved = ExcelFileSaver.saveExcelFile(
                    suggestedName = ExcelFileSaver.buildSafeFileName(
                        title = examTitle,
                        fallback = "exam-$examId",
                        suffix = "direct-grades-template"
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

                val preview = examRepository.previewDirectGradesExcelImport(
                    examId = examId,
                    fileBytes = bytes,
                    fileName = fileName
                )
                updateState {
                    it.copy(
                        isUploadingPreview = false,
                        maxScore = preview.maxScore,
                        preview = preview,
                        items = preview.items,
                        selectedFilter = ImportDirectGradeFilter.ALL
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

    override fun onSelectFilter(filter: ImportDirectGradeFilter) {
        updateState { it.copy(selectedFilter = filter) }
    }

    override fun onClickEditItem(item: ParsedDirectGradeImportItem) {
        val error = DirectGradeValidator.validateScoreInput(
            scoreInput = item.score?.toString().orEmpty(),
            absent = item.absent,
            maxScore = state.value.maxScore
        )
        updateState {
            it.copy(editingDraft = EditDirectGradeDraft.fromParsedItem(item, error))
        }
    }

    override fun onClickRemoveItem(item: ParsedDirectGradeImportItem) {
        updateState { current ->
            current.copy(items = current.items.filterNot { it.rowNumber == item.rowNumber })
        }
    }

    override fun onClickExcludeInvalidRows() {
        updateState { current ->
            current.copy(
                items = current.items.filter { current.isRowValid(it) },
                selectedFilter = ImportDirectGradeFilter.ALL
            )
        }
    }

    override fun onClickSaveGrades() {
        val current = state.value
        if (!current.canSave) return

        val entries = current.items.mapNotNull { item ->
            val studentId = item.studentId ?: return@mapNotNull null
            DirectGradeEntryParam(
                studentId = studentId,
                score = if (item.absent) null else item.score,
                absent = item.absent,
                notes = item.notes?.trim()?.ifEmpty { null }
            )
        }

        if (entries.size != current.items.size) return

        updateState { it.copy(isSavingGrades = true) }
        launch(
            block = {
                val result = examRepository.saveDirectGrades(
                    examId = examId,
                    entries = entries
                )
                updateState { it.copy(isSavingGrades = false) }
                showSnackBar(
                    title = UiText.DynamicString(
                        getString(Res.string.direct_grades_saved_successfully, result.savedCount)
                    ),
                    isSuccess = true
                )
                popBackStack(DIRECT_GRADES_IMPORTED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isSavingGrades = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_direct_grades),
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
        if (draft.validationError != null) return

        val parsedScore = if (draft.absent) null else draft.scoreInput.trim().toDoubleOrNull()
        updateState { current ->
            val updatedItems = current.items.map { existing ->
                if (existing.rowNumber == draft.rowNumber) {
                    existing.copy(
                        score = parsedScore,
                        absent = draft.absent,
                        notes = draft.notes.trim().ifEmpty { null },
                        valid = existing.studentId != null,
                        errors = if (existing.studentId != null) emptyList() else existing.errors
                    )
                } else {
                    existing
                }
            }
            current.copy(items = updatedItems, editingDraft = null)
        }
    }

    override fun onEditDraftScoreChange(value: String) {
        updateState { current ->
            val draft = current.editingDraft ?: return@updateState current
            val error = DirectGradeValidator.validateScoreInput(
                scoreInput = value,
                absent = draft.absent,
                maxScore = current.maxScore
            )
            current.copy(
                editingDraft = draft.copy(scoreInput = value, validationError = error)
            )
        }
    }

    override fun onEditDraftAbsentToggle(absent: Boolean) {
        updateState { current ->
            val draft = current.editingDraft ?: return@updateState current
            val error = DirectGradeValidator.validateScoreInput(
                scoreInput = draft.scoreInput,
                absent = absent,
                maxScore = current.maxScore
            )
            current.copy(
                editingDraft = draft.copy(absent = absent, validationError = error)
            )
        }
    }

    override fun onEditDraftNotesChange(value: String) {
        updateState { current ->
            val draft = current.editingDraft ?: return@updateState current
            current.copy(editingDraft = draft.copy(notes = value))
        }
    }

    companion object {
        const val DIRECT_GRADES_IMPORTED = "direct_grades_imported"
    }
}
