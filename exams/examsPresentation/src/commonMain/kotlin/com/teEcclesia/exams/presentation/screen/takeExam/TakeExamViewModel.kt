package com.teEcclesia.exams.presentation.screen.takeExam

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.compressImage
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SubmitAnswerParam
import com.teEcclesia.exams.domain.model.SubmitBlankAnswerParam
import com.teEcclesia.exams.domain.model.SubmitExamParam
import com.teEcclesia.exams.domain.model.SubmitMatchedPairParam
import com.teEcclesia.exams.domain.model.TakeExamQuestion
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.exams.presentation.audio.AudioRecordingData
import com.teEcclesia.exams.presentation.screen.myExams.MyExamsViewModel.Companion.EXAM_SUBMITTED
import com.teEcclesia.exams.presentation.shared.mapper.mimeTypeFromFileName
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import com.teEcclesia.shared.domain.model.toSafeByteArray
import com.teEcclesia.shared.domain.utils.toUtcInstant
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitCameraType
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openCameraPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.getString
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.audio_recording_failed
import teecclesia.designsystem.generated.resources.captured_photo_label
import teecclesia.designsystem.generated.resources.exam_submitted_successfully
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.failed_to_load_file
import teecclesia.designsystem.generated.resources.failed_to_submit_exam
import teecclesia.designsystem.generated.resources.failed_to_upload_media
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

class TakeExamViewModel(
    private val examId: Long,
    examTitle: String,
    private val isPreview: Boolean,
    private val examRepository: ExamRepository,
    private val appFlavorConfig: AppFlavorConfig
) : BaseViewModel<TakeExamUiState>(
    TakeExamUiState(
        examId = examId,
        examTitle = examTitle,
        isPreview = isPreview,
        isCameraSupported = appFlavorConfig.isCameraSupported,
        isKidsVersion = appFlavorConfig.isKidsVersion
    )
),
    TakeExamInteractionListener {

    private var timerJob: Job? = null
    private var downloadPdfJob: Job? = null

    init {
        loadExamDetails()
    }

    private fun loadExamDetails() {
        updateState { it.copy(isLoading = true, isError = false) }
        launch(
            block = {
                val exam = if (isPreview) {
                    examRepository.previewExamAsStudent(examId)
                } else {
                    examRepository.getExamDetailsForSolving(examId)
                }
                val initialAnswers = exam.questions
                    .filter { it.questionType == QuestionType.ORDERING }
                    .associate { question ->
                        question.id to StudentQuestionAnswerState(
                            orderedOptionIds = question.options.map { it.id }
                        )
                    }
                updateState {
                    it.copy(
                        exam = exam,
                        answers = initialAnswers,
                        isLoading = false,
                        isError = false
                    )
                }
                startCountdown(exam.endAt)
            },
            onException = { throwable ->
                updateState { it.copy(isLoading = false, isError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_exams),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    @OptIn(ExperimentalTime::class)
    private fun startCountdown(endAt: LocalDateTime) {
        timerJob?.cancel()
        timerJob = launch(context = dispatchers.default) {
            val endInstant = endAt.toUtcInstant()
            while (isActive) {
                val remaining = (endInstant - Clock.System.now()).inWholeSeconds.coerceAtLeast(0L)
                updateState { it.copy(remainingSeconds = remaining) }
                if (remaining <= 0L) break
                delay(TICKER_INTERVAL_MS.milliseconds)
            }
        }
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onReload() {
        loadExamDetails()
    }

    override fun onToggleHint(questionId: Long) {
        updateState { current ->
            val updated = if (questionId in current.expandedHintQuestionIds) {
                current.expandedHintQuestionIds - questionId
            } else {
                current.expandedHintQuestionIds + questionId
            }
            current.copy(expandedHintQuestionIds = updated)
        }
    }

    override fun onClickZoomImage(url: String) {
        updateState { it.copy(zoomImageUrl = url) }
    }

    override fun onDismissZoomImage() {
        updateState { it.copy(zoomImageUrl = null, zoomLocalImageBytes = null) }
    }

    override fun onSelectSingleOption(questionId: Long, optionId: Long) {
        updateAnswer(questionId) { it.copy(selectedOptionIds = listOf(optionId)) }
    }

    override fun onToggleMultiOption(questionId: Long, optionId: Long) {
        updateAnswer(questionId) { ans ->
            val updated = if (optionId in ans.selectedOptionIds) {
                ans.selectedOptionIds - optionId
            } else {
                ans.selectedOptionIds + optionId
            }
            ans.copy(selectedOptionIds = updated)
        }
    }

    override fun onSelectBoolean(questionId: Long, value: Boolean) {
        updateAnswer(questionId) { it.copy(selectedBoolean = value) }
    }

    override fun onSelectMatchingLeft(questionId: Long, leftOptionId: Long) {
        updateAnswer(questionId) { ans ->
            val nextActive = if (ans.activeMatchingLeftId == leftOptionId) null else leftOptionId
            ans.copy(activeMatchingLeftId = nextActive)
        }
    }

    override fun onSelectMatchingRight(questionId: Long, rightMatchKey: String) {
        updateAnswer(questionId) { ans ->
            val leftId = ans.activeMatchingLeftId ?: return@updateAnswer ans
            val updated = ans.matchedPairs
                .filterValues { it != rightMatchKey }
                .toMutableMap()
            updated[leftId] = rightMatchKey
            ans.copy(
                matchedPairs = updated,
                activeMatchingLeftId = null
            )
        }
    }

    override fun onClearMatchingPair(questionId: Long, leftOptionId: Long) {
        updateAnswer(questionId) { ans ->
            val updated = ans.matchedPairs.toMutableMap()
            updated.remove(leftOptionId)
            ans.copy(matchedPairs = updated)
        }
    }

    override fun onMoveOrderingItemUp(questionId: Long, index: Int) {
        moveOrderingItem(questionId, index, -1)
    }

    override fun onMoveOrderingItemDown(questionId: Long, index: Int) {
        moveOrderingItem(questionId, index, 1)
    }

    private fun moveOrderingItem(questionId: Long, index: Int, delta: Int) {
        updateAnswer(questionId) { ans ->
            val target = index + delta
            if (index !in ans.orderedOptionIds.indices || target !in ans.orderedOptionIds.indices) {
                return@updateAnswer ans
            }
            val mutable = ans.orderedOptionIds.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(target, item)
            ans.copy(orderedOptionIds = mutable)
        }
    }

    override fun onTextAnswerChange(questionId: Long, text: String) {
        updateAnswer(questionId) { it.copy(text = text) }
    }

    override fun onBlankAnswerChange(questionId: Long, blankIndex: Int, text: String) {
        updateAnswer(questionId) { ans ->
            val updated = ans.blankAnswers.toMutableMap()
            updated[blankIndex] = text
            ans.copy(blankAnswers = updated)
        }
    }

    override fun onPickFileForQuestion(question: TakeExamQuestion) {
        val currentAns = state.value.answers[question.id]
        if (currentAns?.isUploading == true) return

        val pickerType = when (question.allowedFileTypes?.uppercase()) {
            FILE_TYPE_IMAGE -> FileKitType.Image
            FILE_TYPE_PDF -> FileKitType.File(extensions = listOf("pdf"))
            else -> FileKitType.File(extensions = listOf("pdf", "png", "jpg", "jpeg", "webp"))
        }

        launch(
            block = {
                val file = FileKit.openFilePicker(
                    type = pickerType,
                    mode = FileKitMode.Single
                ) ?: return@launch
                val bytes = file.readBytes()
                uploadQuestionFile(
                    questionId = question.id,
                    bytes = bytes,
                    fileName = file.name,
                    mimeType = mimeTypeFromFileName(file.name)
                )
            },
            onException = { throwable ->
                updateAnswer(question.id) { it.copy(isUploading = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_media),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onCapturePhotoForQuestion(question: TakeExamQuestion) {
        if (!appFlavorConfig.isCameraSupported) return
        val currentAns = state.value.answers[question.id]
        if (currentAns?.isUploading == true) return

        launch(
            block = {
                val file = FileKit.openCameraPicker(type = FileKitCameraType.Photo)
                    ?: return@launch
                val bytes = file.readBytes()
                val cleanName = "${getString(Res.string.captured_photo_label)}.jpg"
                uploadQuestionFile(
                    questionId = question.id,
                    bytes = bytes,
                    fileName = cleanName,
                    mimeType = MIME_IMAGE_JPEG
                )
            },
            onException = { throwable ->
                updateAnswer(question.id) { it.copy(isUploading = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_media),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private suspend fun uploadQuestionFile(
        questionId: Long,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ) {
        val isImage = mimeType.startsWith("image/", ignoreCase = true)
        val compressedBytes = if (isImage) {
            compressImage(bytes = bytes)
        } else {
            bytes
        }
        val effectiveMimeType = if (isImage) MIME_IMAGE_JPEG else mimeType
        val effectiveFileName = if (isImage) {
            val baseName = fileName.substringBeforeLast('.').ifEmpty { DEFAULT_IMAGE_NAME }
            "$baseName.jpg"
        } else {
            fileName
        }

        if (state.value.isPreview) {
            updateAnswer(questionId) {
                it.copy(
                    uploadedFileUrl = null,
                    uploadedFileRelativePath = effectiveFileName,
                    uploadedFileName = effectiveFileName,
                    uploadedFileMimeType = effectiveMimeType,
                    uploadedFileSizeBytes = compressedBytes.size.toLong(),
                    localFileBytes = compressedBytes.toSafeByteArray(),
                    isUploading = false
                )
            }
            return
        }
        updateAnswer(questionId) { it.copy(isUploading = true) }
        val uploaded = examRepository.uploadAnswerMedia(
            examId = examId,
            questionId = questionId,
            bytes = compressedBytes,
            fileName = effectiveFileName,
            mimeType = effectiveMimeType
        )
        updateAnswer(questionId) {
            it.copy(
                uploadedFileUrl = uploaded.publicUrl,
                uploadedFileRelativePath = uploaded.relativePath,
                uploadedFileName = uploaded.fileName,
                uploadedFileMimeType = uploaded.mimeType,
                uploadedFileSizeBytes = uploaded.sizeBytes,
                localFileBytes = compressedBytes.toSafeByteArray(),
                isUploading = false
            )
        }
    }

    override fun onRemoveUploadedFile(questionId: Long) {
        updateAnswer(questionId) {
            it.copy(
                uploadedFileUrl = null,
                uploadedFileRelativePath = null,
                uploadedFileName = null,
                uploadedFileMimeType = null,
                uploadedFileSizeBytes = null,
                localFileBytes = null,
                isUploading = false
            )
        }
    }

    override fun onPreviewUploadedFile(questionId: Long) {
        val ans = state.value.answers[questionId] ?: return
        val isImage = ans.uploadedFileMimeType?.startsWith("image/", ignoreCase = true) == true
        val localBytes = ans.localFileBytes
        if (localBytes != null) {
            if (isImage) {
                updateState { it.copy(zoomLocalImageBytes = localBytes, zoomImageUrl = null) }
            } else {
                updateState {
                    it.copy(
                        isPdfViewerVisible = true,
                        pdfBytes = localBytes,
                        isLoadingPdf = false,
                        isPdfError = false,
                        activePdfUrl = null
                    )
                }
            }
            return
        }
        val url = ans.uploadedFileUrl ?: return
        if (isImage) {
            updateState { it.copy(zoomImageUrl = url, zoomLocalImageBytes = null) }
        } else {
            downloadPdf(url)
        }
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

    override fun onAudioRecorded(questionId: Long, recording: AudioRecordingData) {
        if (appFlavorConfig.isKidsVersion) return
        if (state.value.isPreview) {
            updateAnswer(questionId) {
                it.copy(
                    localAudioBytes = recording.bytes.toSafeByteArray(),
                    audioDurationSeconds = recording.durationSeconds,
                    uploadedFileUrl = null,
                    uploadedFileRelativePath = recording.fileName,
                    uploadedFileName = recording.fileName,
                    uploadedFileMimeType = recording.mimeType,
                    uploadedFileSizeBytes = recording.bytes.size.toLong(),
                    isUploading = false
                )
            }
            return
        }
        updateAnswer(questionId) {
            it.copy(
                localAudioBytes = recording.bytes.toSafeByteArray(),
                audioDurationSeconds = recording.durationSeconds,
                isUploading = true
            )
        }
        launch(
            block = {
                val uploaded = examRepository.uploadAnswerMedia(
                    examId = examId,
                    questionId = questionId,
                    bytes = recording.bytes,
                    fileName = recording.fileName,
                    mimeType = recording.mimeType
                )
                updateAnswer(questionId) {
                    it.copy(
                        uploadedFileUrl = uploaded.publicUrl,
                        uploadedFileRelativePath = uploaded.relativePath,
                        uploadedFileName = uploaded.fileName,
                        uploadedFileMimeType = uploaded.mimeType,
                        uploadedFileSizeBytes = uploaded.sizeBytes,
                        isUploading = false
                    )
                }
            },
            onException = { throwable ->
                updateAnswer(questionId) { it.copy(isUploading = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_media),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onAudioError(throwable: Throwable) {
        showSnackBar(
            title = UiText.StringRes(Res.string.audio_recording_failed),
            message = getLocalizedErrorMessage(throwable),
            isSuccess = false
        )
    }

    override fun onRemoveAudio(questionId: Long) {
        updateAnswer(questionId) {
            it.copy(
                localAudioBytes = null,
                audioDurationSeconds = 0,
                uploadedFileUrl = null,
                uploadedFileRelativePath = null,
                uploadedFileName = null,
                uploadedFileMimeType = null,
                uploadedFileSizeBytes = null,
                isUploading = false
            )
        }
    }

    private fun updateAnswer(
        questionId: Long,
        transform: (StudentQuestionAnswerState) -> StudentQuestionAnswerState
    ) {
        updateState { current ->
            val existing = current.answers[questionId] ?: StudentQuestionAnswerState()
            val updated = current.answers.toMutableMap()
            updated[questionId] = transform(existing)
            current.copy(answers = updated)
        }
    }

    override fun onClickSubmit() {
        if (state.value.isPreview) return
        if (state.value.isSubmitEnabled()) {
            updateState { it.copy(showConfirmDialog = true) }
        }
    }

    override fun onDismissConfirmDialog() {
        updateState { it.copy(showConfirmDialog = false) }
    }

    override fun onConfirmSubmit() {
        if (state.value.isPreview) return
        updateState { it.copy(showConfirmDialog = false, isSubmitting = true) }
        val currentAnswers = state.value.answers
        val orderedQuestions = state.value.exam?.questions.orEmpty()

        val answerParams = orderedQuestions.map { question ->
            buildSubmitAnswerParam(
                question = question,
                ans = currentAnswers[question.id] ?: StudentQuestionAnswerState()
            )
        }

        launch(
            block = {
                examRepository.submitExam(examId, SubmitExamParam(answers = answerParams))
                snackBarManager.showSnackBar(
                    title = UiText.StringRes(Res.string.exam_submitted_successfully),
                    isSuccess = true
                )
                popBackStack(EXAM_SUBMITTED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isSubmitting = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_submit_exam),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun buildSubmitAnswerParam(
        question: TakeExamQuestion,
        ans: StudentQuestionAnswerState
    ): SubmitAnswerParam {
        return SubmitAnswerParam(
            questionId = question.id,
            answerText = if (
                question.questionType == QuestionType.SHORT_ANSWER ||
                question.questionType == QuestionType.ESSAY
            ) {
                ans.text.trim()
            } else {
                null
            },
            selectedBoolean = if (question.questionType == QuestionType.TRUE_FALSE) {
                ans.selectedBoolean
            } else {
                null
            },
            selectedOptionIds = if (
                question.questionType == QuestionType.MULTIPLE_CHOICE_SINGLE ||
                question.questionType == QuestionType.MULTIPLE_CHOICE_MULTI
            ) {
                ans.selectedOptionIds
            } else {
                null
            },
            matchedPairs = if (question.questionType == QuestionType.MATCHING) {
                ans.matchedPairs.entries.map { entry ->
                    SubmitMatchedPairParam(
                        leftOptionId = entry.key,
                        rightMatchKey = entry.value
                    )
                }
            } else {
                null
            },
            orderedOptionIds = if (question.questionType == QuestionType.ORDERING) {
                ans.orderedOptionIds
            } else {
                null
            },
            blankAnswers = if (question.questionType == QuestionType.FILL_IN_THE_BLANK) {
                ans.blankAnswers.entries
                    .sortedBy { it.key }
                    .map { entry ->
                        SubmitBlankAnswerParam(
                            blankIndex = entry.key,
                            text = entry.value.trim()
                        )
                    }
            } else {
                null
            },
            fileUrl = if (
                question.questionType == QuestionType.FILE_UPLOAD ||
                question.questionType == QuestionType.AUDIO_RECORDING
            ) {
                ans.uploadedFileRelativePath
            } else {
                null
            },
            fileName = ans.uploadedFileName,
            fileMimeType = ans.uploadedFileMimeType,
            fileSizeBytes = ans.uploadedFileSizeBytes,
            audioDurationSeconds = if (question.questionType == QuestionType.AUDIO_RECORDING) {
                ans.audioDurationSeconds
            } else {
                null
            }
        )
    }

    private companion object {
        const val TICKER_INTERVAL_MS = 1000L
        const val FILE_TYPE_IMAGE = "IMAGE"
        const val FILE_TYPE_PDF = "PDF"
        const val MIME_IMAGE_JPEG = "image/jpeg"
        const val DEFAULT_IMAGE_NAME = "image"
    }
}
