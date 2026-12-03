package com.teEcclesia.exams.presentation.screen.addEditBankQuestion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.copticKeyboard.CopticKeyboard
import com.teEcclesia.designsystem.components.copticKeyboard.CopticKeyboardToggleChip
import com.teEcclesia.designsystem.components.copticKeyboard.DisablePlatformSoftwareKeyboard
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.AudioRecordingConfigSection
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.FileUploadConfigSection
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.FillInTheBlankEditor
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.MatchingPairsEditor
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.McqOptionsEditor
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.OrderingItemsEditor
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.ShortAnswerEditor
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components.TrueFalseEditor
import com.teEcclesia.exams.presentation.shared.components.ExamSelectorField
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.LessonPickerSheet
import com.teEcclesia.exams.presentation.shared.components.QuestionImagePreview
import com.teEcclesia.exams.presentation.shared.components.QuestionTypePickerSheet
import com.teEcclesia.exams.presentation.shared.components.TakeExamShimmer
import com.teEcclesia.exams.presentation.shared.components.TopicPickerSheet
import com.teEcclesia.exams.presentation.shared.components.copticFocusTarget
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_bank_question
import teecclesia.designsystem.generated.resources.add_helper_image
import teecclesia.designsystem.generated.resources.add_hint
import teecclesia.designsystem.generated.resources.base_points_label
import teecclesia.designsystem.generated.resources.difficulty
import teecclesia.designsystem.generated.resources.edit_bank_question
import teecclesia.designsystem.generated.resources.failed_to_load_bank_questions
import teecclesia.designsystem.generated.resources.hint_label
import teecclesia.designsystem.generated.resources.hint_placeholder
import teecclesia.designsystem.generated.resources.lessons
import teecclesia.designsystem.generated.resources.level_label
import teecclesia.designsystem.generated.resources.no_lesson
import teecclesia.designsystem.generated.resources.no_topic
import teecclesia.designsystem.generated.resources.question_text_hint
import teecclesia.designsystem.generated.resources.save_changes
import teecclesia.designsystem.generated.resources.select_question_type
import teecclesia.designsystem.generated.resources.topics
import teecclesia.designsystem.generated.resources.uploading_media

@Composable
fun AddEditBankQuestionScreen(
    levelId: Long,
    levelName: String,
    questionId: Long?,
    viewModel: AddEditBankQuestionViewModel = koinViewModel(
        parameters = { parametersOf(levelId, levelName, questionId) }
    )
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    AddEditBankQuestionContent(state = state, listener = viewModel)
}

@Composable
private fun AddEditBankQuestionContent(
    state: AddEditBankQuestionUiState,
    listener: AddEditBankQuestionInteractionListener
) {
    val titleRes = if (state.questionId == null) {
        Res.string.add_bank_question
    } else {
        Res.string.edit_bank_question
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val focusCopticTarget: (BankQuestionCopticTarget) -> Unit = { target ->
        if (state.isCopticKeyboardEnabled) {
            keyboardController?.hide()
        }
        listener.onFocusCopticTarget(target)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        ScreenHeader(
            title = stringResource(titleRes),
            onClickBack = listener::onClickBack,
            trailingContent = {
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
        )

        when {
            state.isLoading -> {
                TakeExamShimmer(modifier = Modifier.weight(1f))
            }

            state.isError -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_bank_questions),
                    onRetry = listener::onReload,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                DisablePlatformSoftwareKeyboard(disabled = state.isCopticKeyboardEnabled) {
                    AddEditBankQuestionFormBody(
                        state = state,
                        listener = listener,
                        onFocusCopticTarget = focusCopticTarget,
                        modifier = Modifier.weight(1f)
                    )
                }

                AnimatedVisibility(
                    visible = state.isCopticKeyboardEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val supportsNewLine = state.activeCopticTarget is BankQuestionCopticTarget.QuestionText ||
                        state.activeCopticTarget is BankQuestionCopticTarget.Hint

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

    QuestionTypePickerSheet(
        isVisible = state.isTypePickerVisible,
        selectedType = state.questionType,
        includeAllOption = false,
        onSelectType = { type ->
            if (type != null) listener.onSelectQuestionType(type)
        },
        onDismiss = listener::onDismissQuestionTypeSheet
    )

    TopicPickerSheet(
        isVisible = state.isTopicPickerVisible,
        title = stringResource(Res.string.topics),
        topics = state.topics,
        selectedTopic = state.selectedTopic,
        nullOptionLabel = stringResource(Res.string.no_topic),
        onSelectTopic = listener::onSelectTopic,
        onDismiss = listener::onDismissTopicSheet
    )

    LessonPickerSheet(
        isVisible = state.isLessonPickerVisible,
        title = stringResource(Res.string.lessons),
        lessons = state.selectedTopic?.lessons.orEmpty(),
        selectedLesson = state.selectedLesson,
        nullOptionLabel = stringResource(Res.string.no_lesson),
        onSelectLesson = listener::onSelectLesson,
        onDismiss = listener::onDismissLessonSheet
    )

    ImageViewerDialog(
        isVisible = state.zoomImageUrl != null,
        model = state.zoomImageUrl,
        onDismiss = listener::onDismissZoomImage
    )
}

@Composable
private fun AddEditBankQuestionFormBody(
    state: AddEditBankQuestionUiState,
    listener: AddEditBankQuestionInteractionListener,
    onFocusCopticTarget: (BankQuestionCopticTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Theme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(Res.string.level_label, state.levelName),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary
            )
        }

        ExamSelectorField(
            label = stringResource(Res.string.select_question_type),
            value = stringResource(state.questionType.toLabelResource()),
            onClick = listener::onClickSelectQuestionType,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        ExamSelectorField(
            label = stringResource(Res.string.topics),
            value = state.selectedTopic?.name ?: stringResource(Res.string.no_topic),
            onClick = listener::onClickSelectTopic,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        val selectedTopic = state.selectedTopic
        if (selectedTopic != null && selectedTopic.lessons.isNotEmpty()) {
            ExamSelectorField(
                label = stringResource(Res.string.lessons),
                value = state.selectedLesson?.let {
                    formatLessonLabel(it.lessonNumber, it.title)
                } ?: stringResource(Res.string.no_lesson),
                onClick = listener::onClickSelectLesson,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.difficulty),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestionDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = state.difficulty == diff,
                        onClick = { listener.onSelectDifficulty(diff) },
                        label = {
                            Text(
                                text = stringResource(diff.toLabelResource()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onSurface
                            )
                        }
                    )
                }
            }
        }

        CustomTextField(
            value = state.basePointsText,
            onValueChange = listener::onBasePointsChange,
            labelText = stringResource(Res.string.base_points_label),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused && state.isCopticKeyboardEnabled) {
                        listener.onDismissCopticKeyboard()
                    }
                }
        )

        CustomTextField(
            value = state.questionText,
            onValueChange = listener::onQuestionTextChange,
            labelText = stringResource(Res.string.question_text_hint),
            singleLine = false,
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .copticFocusTarget(
                    isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
                    isActiveTarget = state.activeCopticTarget == BankQuestionCopticTarget.QuestionText,
                    onFocused = { onFocusCopticTarget(BankQuestionCopticTarget.QuestionText) }
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(
                    if (state.isUploadingImage) Res.string.uploading_media else Res.string.add_helper_image
                ),
                state = if (state.isUploadingImage) AppButtonState.Loading else AppButtonState.Enabled,
                onClick = listener::onClickAddHelperImage,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.add_hint),
                onClick = listener::onToggleHintField,
                modifier = Modifier.weight(1f)
            )
        }

        val imageUrl = state.imageUrl
        if (!imageUrl.isNullOrBlank()) {
            QuestionImagePreview(
                imageUrl = imageUrl,
                onClickZoom = { listener.onClickZoomImage(imageUrl) },
                onClickRemove = listener::onRemoveHelperImage,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (state.showHintField) {
            CustomTextField(
                value = state.hint,
                onValueChange = listener::onHintChange,
                labelText = stringResource(Res.string.hint_label),
                supportingText = stringResource(Res.string.hint_placeholder),
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .copticFocusTarget(
                        isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
                        isActiveTarget = state.activeCopticTarget == BankQuestionCopticTarget.Hint,
                        onFocused = { onFocusCopticTarget(BankQuestionCopticTarget.Hint) }
                    )
            )
        }

        QuestionTypeEditorSection(
            state = state,
            listener = listener,
            onFocusCopticTarget = onFocusCopticTarget
        )

        AppButton(
            type = AppButtonType.Primary,
            text = stringResource(
                if (state.questionId == null) Res.string.add_bank_question else Res.string.save_changes
            ),
            onClick = listener::onClickSave,
            state = when {
                state.isSaving -> AppButtonState.Loading
                !state.isSaveEnabled() -> AppButtonState.Disabled
                else -> AppButtonState.Enabled
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        )
    }
}

@Composable
private fun QuestionTypeEditorSection(
    state: AddEditBankQuestionUiState,
    listener: AddEditBankQuestionInteractionListener,
    onFocusCopticTarget: (BankQuestionCopticTarget) -> Unit
) {
    val paddedModifier = Modifier.padding(horizontal = 16.dp)
    when (state.questionType) {
        QuestionType.MULTIPLE_CHOICE_SINGLE -> McqOptionsEditor(
            options = state.options,
            isMultiSelect = false,
            shuffleOptions = state.shuffleOptions,
            allowPartialCredit = state.allowPartialCredit,
            isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
            activeCopticTarget = state.activeCopticTarget,
            onOptionTextChange = listener::onOptionTextChange,
            onFocusOption = { id -> onFocusCopticTarget(BankQuestionCopticTarget.OptionText(id)) },
            onToggleCorrect = listener::onSelectSingleCorrectOption,
            onMoveUp = listener::onMoveOptionUp,
            onMoveDown = listener::onMoveOptionDown,
            onDeleteOption = listener::onDeleteOption,
            onAddOption = listener::onAddOption,
            onShuffleOptionsChange = listener::onShuffleOptionsChange,
            onAllowPartialCreditChange = listener::onAllowPartialCreditChange,
            modifier = paddedModifier
        )

        QuestionType.MULTIPLE_CHOICE_MULTI -> McqOptionsEditor(
            options = state.options,
            isMultiSelect = true,
            shuffleOptions = state.shuffleOptions,
            allowPartialCredit = state.allowPartialCredit,
            isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
            activeCopticTarget = state.activeCopticTarget,
            onOptionTextChange = listener::onOptionTextChange,
            onFocusOption = { id -> onFocusCopticTarget(BankQuestionCopticTarget.OptionText(id)) },
            onToggleCorrect = listener::onToggleMultiCorrectOption,
            onMoveUp = listener::onMoveOptionUp,
            onMoveDown = listener::onMoveOptionDown,
            onDeleteOption = listener::onDeleteOption,
            onAddOption = listener::onAddOption,
            onShuffleOptionsChange = listener::onShuffleOptionsChange,
            onAllowPartialCreditChange = listener::onAllowPartialCreditChange,
            modifier = paddedModifier
        )

        QuestionType.TRUE_FALSE -> TrueFalseEditor(
            correctBoolean = state.correctBoolean,
            onCorrectBooleanChange = listener::onCorrectBooleanChange,
            modifier = paddedModifier
        )

        QuestionType.MATCHING -> MatchingPairsEditor(
            pairs = state.options,
            allowPartialCredit = state.allowPartialCredit,
            isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
            activeCopticTarget = state.activeCopticTarget,
            onLeftTextChange = listener::onOptionTextChange,
            onRightTextChange = listener::onOptionMatchTextChange,
            onFocusLeft = { id -> onFocusCopticTarget(BankQuestionCopticTarget.OptionText(id)) },
            onFocusRight = { id -> onFocusCopticTarget(BankQuestionCopticTarget.OptionMatchText(id)) },
            onDeletePair = listener::onDeleteOption,
            onAddPair = listener::onAddOption,
            onAllowPartialCreditChange = listener::onAllowPartialCreditChange,
            modifier = paddedModifier
        )

        QuestionType.ORDERING -> OrderingItemsEditor(
            items = state.options,
            allowPartialCredit = state.allowPartialCredit,
            isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
            activeCopticTarget = state.activeCopticTarget,
            onItemTextChange = listener::onOptionTextChange,
            onFocusItem = { id -> onFocusCopticTarget(BankQuestionCopticTarget.OptionText(id)) },
            onMoveItem = listener::onMoveOption,
            onDeleteItem = listener::onDeleteOption,
            onAddItem = listener::onAddOption,
            onAllowPartialCreditChange = listener::onAllowPartialCreditChange,
            modifier = paddedModifier
        )

        QuestionType.SHORT_ANSWER -> ShortAnswerEditor(
            isAutoGraded = state.isAutoGraded,
            normalizeArabic = state.normalizeArabic,
            normalizeCopticDiacritics = state.normalizeCopticDiacritics,
            caseSensitive = state.caseSensitive,
            acceptedAnswers = state.acceptedAnswers,
            isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
            activeCopticTarget = state.activeCopticTarget,
            onIsAutoGradedChange = listener::onIsAutoGradedChange,
            onNormalizeArabicChange = listener::onNormalizeArabicChange,
            onNormalizeCopticDiacriticsChange = listener::onNormalizeCopticDiacriticsChange,
            onCaseSensitiveChange = listener::onCaseSensitiveChange,
            onAnswerTextChange = listener::onAcceptedAnswerTextChange,
            onFocusAnswer = { id -> onFocusCopticTarget(BankQuestionCopticTarget.AcceptedAnswer(id)) },
            onAddAnswer = { listener.onAddAcceptedAnswer(blankIndex = 1) },
            onDeleteAnswer = listener::onDeleteAcceptedAnswer,
            modifier = paddedModifier
        )

        QuestionType.FILL_IN_THE_BLANK -> FillInTheBlankEditor(
            blankIndices = state.detectedBlankIndices(),
            isAutoGraded = state.isAutoGraded,
            allowPartialCredit = state.allowPartialCredit,
            normalizeArabic = state.normalizeArabic,
            normalizeCopticDiacritics = state.normalizeCopticDiacritics,
            caseSensitive = state.caseSensitive,
            acceptedAnswers = state.acceptedAnswers,
            isCopticKeyboardEnabled = state.isCopticKeyboardEnabled,
            activeCopticTarget = state.activeCopticTarget,
            onInsertBlank = listener::onInsertBlank,
            onIsAutoGradedChange = listener::onIsAutoGradedChange,
            onAllowPartialCreditChange = listener::onAllowPartialCreditChange,
            onNormalizeArabicChange = listener::onNormalizeArabicChange,
            onNormalizeCopticDiacriticsChange = listener::onNormalizeCopticDiacriticsChange,
            onCaseSensitiveChange = listener::onCaseSensitiveChange,
            onAnswerTextChange = listener::onAcceptedAnswerTextChange,
            onFocusAnswer = { id -> onFocusCopticTarget(BankQuestionCopticTarget.AcceptedAnswer(id)) },
            onAddAnswerForBlank = listener::onAddAcceptedAnswer,
            onDeleteAnswer = listener::onDeleteAcceptedAnswer,
            modifier = paddedModifier
        )

        QuestionType.ESSAY -> Unit
        QuestionType.FILE_UPLOAD -> FileUploadConfigSection(
            selectedOption = state.allowedFileType,
            onSelectOption = listener::onSelectAllowedFileType
        )

        QuestionType.AUDIO_RECORDING -> AudioRecordingConfigSection(
            maxDurationSeconds = state.maxAudioDurationSeconds,
            onSelectDurationSeconds = listener::onSelectMaxAudioDuration
        )
    }
}

@Preview
@Composable
private fun AddEditBankQuestionScreenPreview() {
    Theme {
        AddEditBankQuestionContent(
            state = AddEditBankQuestionUiState(
                levelId = 1L,
                levelName = "المستوى الأول",
                isLoading = false
            ),
            listener = object : AddEditBankQuestionInteractionListener {
                override fun onClickBack() = Unit
                override fun onReload() = Unit
                override fun onClickSelectQuestionType() = Unit
                override fun onSelectQuestionType(type: QuestionType) = Unit
                override fun onDismissQuestionTypeSheet() = Unit
                override fun onClickSelectTopic() = Unit
                override fun onSelectTopic(topic: QuestionTopic?) = Unit
                override fun onDismissTopicSheet() = Unit
                override fun onClickSelectLesson() = Unit
                override fun onSelectLesson(lesson: QuestionTopicLesson?) = Unit
                override fun onDismissLessonSheet() = Unit
                override fun onSelectDifficulty(difficulty: QuestionDifficulty) = Unit
                override fun onQuestionTextChange(text: String) = Unit
                override fun onInsertBlank() = Unit
                override fun onBasePointsChange(pointsText: String) = Unit
                override fun onToggleHintField() = Unit
                override fun onHintChange(hint: String) = Unit
                override fun onClickAddHelperImage() = Unit
                override fun onRemoveHelperImage() = Unit
                override fun onClickZoomImage(url: String) = Unit
                override fun onDismissZoomImage() = Unit
                override fun onAddOption() = Unit
                override fun onOptionTextChange(localId: Int, text: String) = Unit
                override fun onOptionMatchTextChange(localId: Int, matchText: String) = Unit
                override fun onSelectSingleCorrectOption(localId: Int) = Unit
                override fun onToggleMultiCorrectOption(localId: Int) = Unit
                override fun onMoveOptionUp(localId: Int) = Unit
                override fun onMoveOptionDown(localId: Int) = Unit
                override fun onMoveOption(fromIndex: Int, toIndex: Int) = Unit
                override fun onDeleteOption(localId: Int) = Unit
                override fun onShuffleOptionsChange(shuffle: Boolean) = Unit
                override fun onAllowPartialCreditChange(allow: Boolean) = Unit
                override fun onCorrectBooleanChange(value: Boolean) = Unit
                override fun onIsAutoGradedChange(autoGraded: Boolean) = Unit
                override fun onNormalizeArabicChange(normalize: Boolean) = Unit
                override fun onNormalizeCopticDiacriticsChange(normalize: Boolean) = Unit
                override fun onCaseSensitiveChange(caseSensitive: Boolean) = Unit
                override fun onAddAcceptedAnswer(blankIndex: Int) = Unit
                override fun onAcceptedAnswerTextChange(localId: Int, text: String) = Unit
                override fun onDeleteAcceptedAnswer(localId: Int) = Unit
                override fun onSelectAllowedFileType(option: AllowedFileTypeOption) = Unit
                override fun onSelectMaxAudioDuration(seconds: Int) = Unit
                override fun onToggleCopticKeyboardMode() = Unit
                override fun onFocusCopticTarget(target: BankQuestionCopticTarget) = Unit
                override fun onCopticCharacterInput(character: String) = Unit
                override fun onCopticBackspace() = Unit
                override fun onDismissCopticKeyboard() = Unit
                override fun onClickSave() = Unit
            }
        )
    }
}
