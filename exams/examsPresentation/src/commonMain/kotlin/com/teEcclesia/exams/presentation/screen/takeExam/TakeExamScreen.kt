package com.teEcclesia.exams.presentation.screen.takeExam

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.contextmenu.modifier.filterTextContextMenuComponents
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import com.teEcclesia.designsystem.components.copticKeyboard.CopticKeyboard
import com.teEcclesia.designsystem.components.copticKeyboard.CopticKeyboardToggleChip
import com.teEcclesia.designsystem.components.copticKeyboard.DisablePlatformSoftwareKeyboard
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.createClipEntry
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.TakeExam
import com.teEcclesia.exams.domain.model.TakeExamQuestion
import com.teEcclesia.exams.presentation.audio.AudioRecordingData
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.audio.rememberExamAudioController
import com.teEcclesia.exams.presentation.screen.takeExam.components.ConfirmSubmissionDialog
import com.teEcclesia.exams.presentation.screen.takeExam.components.TakeExamQuestionCard
import com.teEcclesia.exams.presentation.security.NoOpTextToolbar
import com.teEcclesia.exams.presentation.security.PlatformExamGuard
import com.teEcclesia.exams.presentation.shared.components.ExamConfirmDialog
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.TakeExamShimmer
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.confirm_exit_exam_action
import teecclesia.designsystem.generated.resources.confirm_exit_exam_message
import teecclesia.designsystem.generated.resources.confirm_exit_exam_title
import teecclesia.designsystem.generated.resources.exam_progress
import teecclesia.designsystem.generated.resources.exam_resource_copy
import teecclesia.designsystem.generated.resources.exam_resource_default_title
import teecclesia.designsystem.generated.resources.exam_resource_open
import teecclesia.designsystem.generated.resources.exam_time_expired
import teecclesia.designsystem.generated.resources.failed_to_load_exams
import teecclesia.designsystem.generated.resources.ic_clock
import teecclesia.designsystem.generated.resources.preview_mode_notice
import teecclesia.designsystem.generated.resources.submit_exam
import teecclesia.designsystem.generated.resources.time_remaining
import teecclesia.designsystem.generated.resources.time_remaining_days

private const val TOP_CHROME_COLLAPSE_THRESHOLD_PX = 24

@Composable
fun TakeExamScreen(
    examId: Long,
    examTitle: String,
    isPreview: Boolean = false,
    viewModel: TakeExamViewModel = koinViewModel(
        parameters = { parametersOf(examId, examTitle, isPreview) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val audioController = rememberExamAudioController()
    val audioState by audioController.state.collectAsStateWithLifecycle()
    var recordingQuestionId by remember { mutableStateOf<Long?>(null) }

    PlatformExamGuard(
        enabled = state.isGuardActive(),
        preserveClipboardOnNextFocus = state.preserveClipboardOnNextFocus,
        onClipboardPreservedConsumed = viewModel::onClipboardPreservedConsumed,
        onBackPressed = {
            if (state.isCopticKeyboardEnabled) {
                viewModel.onDismissCopticKeyboard()
            } else {
                viewModel.onClickBack()
            }
        },
        onReturnedFromBackground = viewModel::onReturnedFromBackground,
        onScreenshotDetected = viewModel::onScreenshotDetected
    )

    val content: @Composable () -> Unit = {
        TakeExamContent(
            state = state,
            audioState = audioState,
            recordingQuestionId = recordingQuestionId,
            onStartAudioRecording = { question ->
                recordingQuestionId = question.id
                audioController.startRecording(
                    maxDurationSeconds = question.maxAudioDurationSeconds,
                    onCompleted = { recording ->
                        recordingQuestionId = null
                        viewModel.onAudioRecorded(question.id, recording)
                    },
                    onError = { error ->
                        recordingQuestionId = null
                        viewModel.onAudioError(error)
                    }
                )
            },
            onStopAudioRecording = audioController::stopRecording,
            onToggleAudioPlayback = { question ->
                val key = "take_audio_${question.id}"
                val ans = state.answers[question.id]
                val localBytes = ans?.localAudioBytes?.bytes
                val remoteUrl = ans?.uploadedFileUrl
                if (localBytes != null) {
                    audioController.togglePlayBytes(key, localBytes, viewModel::onAudioError)
                } else if (!remoteUrl.isNullOrBlank()) {
                    audioController.togglePlayUrl(key, remoteUrl, viewModel::onAudioError)
                }
            },
            listener = viewModel
        )
    }

    if (!state.isPreview) {
        val invisibleSelectionColors = remember {
            TextSelectionColors(
                handleColor = Color.Transparent,
                backgroundColor = Color.Transparent
            )
        }
        DisableSelection {
            CompositionLocalProvider(
                LocalTextToolbar provides NoOpTextToolbar,
                LocalTextSelectionColors provides invisibleSelectionColors
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .filterTextContextMenuComponents { false }
                ) {
                    content()
                }
            }
        }
    } else {
        content()
    }
}

@Composable
private fun TakeExamContent(
    state: TakeExamUiState,
    audioState: ExamAudioState,
    recordingQuestionId: Long?,
    onStartAudioRecording: (TakeExamQuestion) -> Unit,
    onStopAudioRecording: () -> Unit,
    onToggleAudioPlayback: (TakeExamQuestion) -> Unit,
    listener: TakeExamInteractionListener
) {
    val scrollState = rememberScrollState()
    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val isAtTop by remember {
        derivedStateOf { scrollState.value <= TOP_CHROME_COLLAPSE_THRESHOLD_PX }
    }

    val showTopChrome = isAtTop &&
        !isKeyboardOpen &&
        !state.isCopticKeyboardEnabled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .keepScreenOn()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        AnimatedVisibility(
            visible = showTopChrome,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            ScreenHeader(
                title = state.examTitle,
                onClickBack = listener::onClickBack
            )
        }

        when {
            state.isLoading -> {
                TakeExamShimmer(modifier = Modifier.weight(1f))
            }

            state.isError || state.exam == null -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_exams),
                    onRetry = listener::onReload,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                val exam = state.exam
                val visibleQuestions = if (state.isKidsVersion) {
                    exam.questions.filter { it.questionType != QuestionType.AUDIO_RECORDING }
                } else {
                    exam.questions
                }

                AnimatedVisibility(
                    visible = showTopChrome && state.isPreview,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Theme.colorScheme.tertiary.copy(alpha = 0.12f))
                            .border(
                                1.dp,
                                Theme.colorScheme.tertiary.copy(alpha = 0.35f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.preview_mode_notice),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.tertiary
                        )
                    }
                }

                val hasWritingQuestions = state.hasWritingQuestions()
                if (state.remainingSeconds != null || hasWritingQuestions) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.remainingSeconds != null) {
                            ExamCountdownBanner(
                                state = state,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (hasWritingQuestions) {
                            CopticKeyboardToggleChip(
                                isActive = state.isCopticKeyboardEnabled,
                                onClick = {
                                    if (!state.isCopticKeyboardEnabled) {
                                        keyboardController?.hide()
                                    }
                                    listener.onToggleCopticKeyboardMode()
                                }
                            )
                        }
                    }
                }

                ExamProgressBanner(
                    answeredCount = state.answeredCount(),
                    totalCount = visibleQuestions.size
                )

                val isCopticEnabled = state.isCopticKeyboardEnabled
                val uriHandler = LocalUriHandler.current
                val clipboard = LocalClipboard.current
                val scope = rememberCoroutineScope()
                DisablePlatformSoftwareKeyboard(disabled = isCopticEnabled) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                    val resourceUrl = exam.resourceUrl
                    if (!resourceUrl.isNullOrBlank()) {
                        val resourceTitle = exam.resourceLabel?.takeIf { it.isNotBlank() }
                            ?: stringResource(Res.string.exam_resource_default_title)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Theme.colorScheme.surface)
                                .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = resourceTitle,
                                style = Theme.typography.titleSmall,
                                color = Theme.colorScheme.onSurface
                            )
                            Text(
                                text = resourceUrl,
                                style = Theme.typography.bodySmall,
                                color = Theme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppButton(
                                    type = AppButtonType.Primary,
                                    text = stringResource(Res.string.exam_resource_open),
                                    onClick = {
                                        listener.onOpenResourceUrl()
                                        uriHandler.openUri(resourceUrl)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                AppButton(
                                    text = stringResource(Res.string.exam_resource_copy),
                                    type = AppButtonType.Secondary,
                                    onClick = {
                                        scope.launch {
                                            clipboard.setClipEntry(
                                                clipEntry = createClipEntry(
                                                    text = resourceUrl,
                                                    label = resourceTitle
                                                )
                                            )
                                            listener.onCopyResourceUrlSuccess()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    val description = exam.description
                    if (!description.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Theme.colorScheme.surfaceVariant)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = description,
                                style = Theme.typography.bodyMedium,
                                color = Theme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    visibleQuestions.forEachIndexed { index, question ->
                        val answerState = state.answers[question.id] ?: StudentQuestionAnswerState()
                        TakeExamQuestionCard(
                            displayIndex = index + 1,
                            question = question,
                            answerState = answerState,
                            blankIndices = state.questionBlanks(question),
                            isHintExpanded = question.id in state.expandedHintQuestionIds,
                            isCameraSupported = state.isCameraSupported,
                            isKidsVersion = state.isKidsVersion,
                            isRecordingThisQuestion = audioState.isRecording &&
                                recordingQuestionId == question.id,
                            audioState = audioState,
                            isCopticKeyboardEnabled = isCopticEnabled,
                            activeCopticTarget = state.activeCopticTarget,
                            onToggleHint = { listener.onToggleHint(question.id) },
                            onClickZoomImage = listener::onClickZoomImage,
                            onSelectSingleOption = { optId ->
                                listener.onSelectSingleOption(question.id, optId)
                            },
                            onToggleMultiOption = { optId ->
                                listener.onToggleMultiOption(question.id, optId)
                            },
                            onSelectBoolean = { value ->
                                listener.onSelectBoolean(question.id, value)
                            },
                            onSelectMatchingLeft = { leftId ->
                                listener.onSelectMatchingLeft(question.id, leftId)
                            },
                            onSelectMatchingRight = { rightKey ->
                                listener.onSelectMatchingRight(question.id, rightKey)
                            },
                            onClearMatchingPair = { leftId ->
                                listener.onClearMatchingPair(question.id, leftId)
                            },
                            onMoveOrderingItem = { fromIndex, toIndex ->
                                listener.onMoveOrderingItem(question.id, fromIndex, toIndex)
                            },
                            onTextAnswerChange = { text ->
                                listener.onTextAnswerChange(question.id, text)
                            },
                            onBlankAnswerChange = { blankIndex, text ->
                                listener.onBlankAnswerChange(question.id, blankIndex, text)
                            },
                            onFocusTextAnswer = {
                                if (isCopticEnabled) {
                                    keyboardController?.hide()
                                }
                                listener.onFocusCopticTarget(
                                    TakeExamCopticTarget.TextAnswer(question.id)
                                )
                            },
                            onFocusBlankAnswer = { blankIndex ->
                                if (isCopticEnabled) {
                                    keyboardController?.hide()
                                }
                                listener.onFocusCopticTarget(
                                    TakeExamCopticTarget.BlankAnswer(question.id, blankIndex)
                                )
                            },
                            onPickFile = { listener.onPickFileForQuestion(question) },
                            onCapturePhoto = { listener.onCapturePhotoForQuestion(question) },
                            onPreviewFile = { listener.onPreviewUploadedFile(question.id) },
                            onRemoveFile = { listener.onRemoveUploadedFile(question.id) },
                            onStartAudioRecording = { onStartAudioRecording(question) },
                            onStopAudioRecording = onStopAudioRecording,
                            onToggleAudioPlayback = { onToggleAudioPlayback(question) },
                            onRemoveAudio = { listener.onRemoveAudio(question.id) }
                        )
                    }

                    if (!state.isPreview) {
                        AppButton(
                            type = AppButtonType.Primary,
                            text = stringResource(Res.string.submit_exam),
                            onClick = listener::onClickSubmit,
                            state = when {
                                state.isSubmitting -> AppButtonState.Loading
                                !state.isSubmitEnabled() -> AppButtonState.Disabled
                                else -> AppButtonState.Enabled
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 16.dp)
                        )
                    }
                    }
                }

                AnimatedVisibility(
                    visible = state.isCopticKeyboardEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val supportsNewLine = when (val target = state.activeCopticTarget) {
                        is TakeExamCopticTarget.TextAnswer -> {
                            visibleQuestions.firstOrNull { it.id == target.questionId }?.questionType ==
                                QuestionType.ESSAY
                        }

                        is TakeExamCopticTarget.BlankAnswer, null -> false
                    }

                    CopticKeyboard(
                        onCharacterInput = listener::onCopticCharacterInput,
                        onBackspace = listener::onCopticBackspace,
                        onSwitchToSystemKeyboard = {
                            listener.onDismissCopticKeyboard()
                            keyboardController?.show()
                        },
                        onDone = {
                            listener.onDismissCopticKeyboard()
                            focusManager.clearFocus()
                        },
                        supportsNewLine = supportsNewLine
                    )
                }
            }
        }
    }

    if (!state.isPreview) {
        ConfirmSubmissionDialog(
            showDialog = state.showConfirmDialog,
            onConfirm = listener::onConfirmSubmit,
            onDismiss = listener::onDismissConfirmDialog
        )

        ExamConfirmDialog(
            isVisible = state.showExitConfirmDialog,
            title = stringResource(Res.string.confirm_exit_exam_title),
            message = stringResource(Res.string.confirm_exit_exam_message),
            confirmText = stringResource(Res.string.confirm_exit_exam_action),
            onConfirm = listener::onConfirmExitExam,
            onDismiss = listener::onDismissExitConfirmDialog,
            isDestructive = true
        )
    }

    ImageViewerDialog(
        isVisible = state.zoomImageUrl != null || state.zoomLocalImageBytes != null,
        model = state.zoomImageUrl ?: state.zoomLocalImageBytes?.bytes,
        onDismiss = listener::onDismissZoomImage
    )

    PdfViewerDialog(
        isVisible = state.isPdfViewerVisible,
        pdf = state.pdfBytes,
        onDismiss = listener::onDismissPdfViewer,
        isLoading = state.isLoadingPdf,
        isError = state.isPdfError,
        onRetry = listener::onRetryLoadPdf
    )
}

@Composable
private fun ExamCountdownBanner(
    state: TakeExamUiState,
    modifier: Modifier = Modifier
) {
    val remainingSeconds = state.remainingSeconds ?: return
    val isUrgent = state.isTimeUrgent()
    val containerColor = if (isUrgent) {
        Theme.colorScheme.error.copy(alpha = 0.1f)
    } else {
        Theme.colorScheme.surfaceVariant
    }
    val borderColor = if (isUrgent) {
        Theme.colorScheme.error.copy(alpha = 0.3f)
    } else {
        Theme.colorScheme.outlineVariant
    }
    val contentColor = if (isUrgent) Theme.colorScheme.error else Theme.colorScheme.primary
    val timerText = when {
        remainingSeconds <= 0L -> stringResource(Res.string.exam_time_expired)
        state.remainingDays() > 0L -> stringResource(
            Res.string.time_remaining,
            stringResource(
                Res.string.time_remaining_days,
                state.remainingDays(),
                state.formatRemainingClock()
            )
        )

        else -> stringResource(Res.string.time_remaining, state.formatRemainingClock())
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_clock),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = timerText,
            style = Theme.typography.titleSmall,
            color = contentColor
        )
    }
}

@Composable
private fun ExamProgressBanner(
    answeredCount: Int,
    totalCount: Int
) {
    val progress = if (totalCount > 0) {
        (answeredCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(Res.string.exam_progress, answeredCount, totalCount),
            style = Theme.typography.labelMedium,
            color = Theme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

@Preview
@Composable
private fun TakeExamScreenPreview() {
    Theme {
        TakeExamContent(
            state = TakeExamUiState(
                examId = 1L,
                examTitle = "امتحان الطقس",
                remainingSeconds = 3665L,
                isLoading = false,
                exam = TakeExam(
                    id = 1L,
                    attemptId = "attempt-1",
                    title = "امتحان الطقس",
                    description = "أجب عن جميع الأسئلة التالية",
                    totalScore = 20.0,
                    showQuestionPoints = true,
                    startAt = LocalDateTime(2026, 10, 31, 10, 0),
                    endAt = LocalDateTime(2026, 10, 31, 22, 0),
                    durationMinutes = null,
                    startedAt = null,
                    effectiveEndAt = LocalDateTime(2026, 10, 31, 22, 0),
                    resourceUrl = null,
                    resourceLabel = null,
                    questions = listOf(
                        TakeExamQuestion(
                            id = 1L,
                            questionType = QuestionType.ESSAY,
                            questionText = "ما هي طقوس صلاة العشية؟",
                            questionOrder = 1,
                            scaledPoints = 20.0,
                            hint = "اذكر الألحان الأساسية",
                            imageUrl = null,
                            options = emptyList(),
                            matchingLeftItems = emptyList(),
                            matchingRightItems = emptyList(),
                            blankCount = 0,
                            allowedFileTypes = null,
                            maxAudioDurationSeconds = null
                        )
                    )
                )
            ),
            audioState = ExamAudioState(),
            recordingQuestionId = null,
            onStartAudioRecording = {},
            onStopAudioRecording = {},
            onToggleAudioPlayback = {},
            listener = object : TakeExamInteractionListener {
                override fun onClickBack() = Unit
                override fun onClickSubmit() = Unit
                override fun onConfirmSubmit() = Unit
                override fun onDismissConfirmDialog() = Unit
                override fun onConfirmExitExam() = Unit
                override fun onDismissExitConfirmDialog() = Unit
                override fun onReturnedFromBackground() = Unit
                override fun onScreenshotDetected() = Unit
                override fun onOpenResourceUrl() = Unit
                override fun onCopyResourceUrlSuccess() = Unit
                override fun onClipboardPreservedConsumed() = Unit
                override fun onReload() = Unit
                override fun onToggleHint(questionId: Long) = Unit
                override fun onClickZoomImage(url: String) = Unit
                override fun onDismissZoomImage() = Unit
                override fun onSelectSingleOption(questionId: Long, optionId: Long) = Unit
                override fun onToggleMultiOption(questionId: Long, optionId: Long) = Unit
                override fun onSelectBoolean(questionId: Long, value: Boolean) = Unit
                override fun onSelectMatchingLeft(questionId: Long, leftOptionId: Long) = Unit
                override fun onSelectMatchingRight(questionId: Long, rightMatchKey: String) = Unit
                override fun onClearMatchingPair(questionId: Long, leftOptionId: Long) = Unit
                override fun onMoveOrderingItem(questionId: Long, fromIndex: Int, toIndex: Int) = Unit
                override fun onTextAnswerChange(questionId: Long, text: String) = Unit
                override fun onBlankAnswerChange(questionId: Long, blankIndex: Int, text: String) = Unit
                override fun onToggleCopticKeyboardMode() = Unit
                override fun onFocusCopticTarget(target: TakeExamCopticTarget) = Unit
                override fun onCopticCharacterInput(character: String) = Unit
                override fun onCopticBackspace() = Unit
                override fun onDismissCopticKeyboard() = Unit
                override fun onPickFileForQuestion(question: TakeExamQuestion) = Unit
                override fun onCapturePhotoForQuestion(question: TakeExamQuestion) = Unit
                override fun onRemoveUploadedFile(questionId: Long) = Unit
                override fun onPreviewUploadedFile(questionId: Long) = Unit
                override fun onDismissPdfViewer() = Unit
                override fun onRetryLoadPdf() = Unit
                override fun onAudioRecorded(questionId: Long, recording: AudioRecordingData) = Unit
                override fun onAudioError(throwable: Throwable) = Unit
                override fun onRemoveAudio(questionId: Long) = Unit
            }
        )
    }
}
