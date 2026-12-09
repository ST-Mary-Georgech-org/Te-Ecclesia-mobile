package com.teEcclesia.exams.presentation.screen.studentExamResult

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.repository.ExamRepository
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_exam_result
import teecclesia.designsystem.generated.resources.failed_to_load_file

class StudentExamResultViewModel(
    private val examId: Long,
    examTitle: String,
    private val examRepository: ExamRepository
) : BaseViewModel<StudentExamResultUiState>(
    StudentExamResultUiState(examTitle = examTitle)
), StudentExamResultInteractionListener {

    init {
        loadResult()
    }

    private fun loadResult() {
        updateState { it.copy(isLoading = true, isError = false) }
        launch(
            block = {
                val detail = examRepository.getMyExamResult(examId)
                updateState {
                    it.copy(
                        detail = detail,
                        isLoading = false,
                        isError = false
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isLoading = false, isError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_exam_result),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRetry() {
        loadResult()
    }

    override fun onClickZoomImage(imageUrl: String) {
        updateState { it.copy(zoomImageUrl = imageUrl) }
    }

    override fun onDismissImageViewer() {
        updateState { it.copy(zoomImageUrl = null) }
    }

    override fun onClickOpenFile(url: String, mimeType: String?) {
        val isPdf = mimeType?.lowercase()?.contains("pdf") == true ||
            url.lowercase().substringBefore('?').endsWith(".pdf")
        if (isPdf) {
            updateState {
                it.copy(
                    isPdfViewerVisible = true,
                    currentPdfUrl = url,
                    pdfBytes = null,
                    isPdfError = false
                )
            }
            loadPdf(url)
        } else {
            updateState { it.copy(zoomImageUrl = url) }
        }
    }

    private fun loadPdf(url: String) {
        updateState { it.copy(isLoadingPdf = true, isPdfError = false) }
        launch(
            block = {
                val bytes = examRepository.downloadFileBytes(url)
                updateState { it.copy(pdfBytes = bytes, isLoadingPdf = false, isPdfError = false) }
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

    override fun onDismissPdfViewer() {
        updateState {
            it.copy(
                isPdfViewerVisible = false,
                pdfBytes = null,
                isLoadingPdf = false,
                isPdfError = false,
                currentPdfUrl = null
            )
        }
    }

    override fun onRetryLoadPdf() {
        state.value.currentPdfUrl?.let(::loadPdf)
    }

    override fun onAudioPlaybackError(throwable: Throwable) {
        showSnackBar(
            title = UiText.StringRes(Res.string.failed_to_load_file),
            message = getLocalizedErrorMessage(throwable),
            isSuccess = false
        )
    }
}
