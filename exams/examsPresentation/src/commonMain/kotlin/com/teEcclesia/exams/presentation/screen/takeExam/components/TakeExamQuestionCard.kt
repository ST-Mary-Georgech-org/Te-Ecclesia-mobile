package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.teEcclesia.exams.presentation.shared.components.copticFocusTarget
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.TextButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.TakeExamQuestion
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.screen.takeExam.StudentQuestionAnswerState
import com.teEcclesia.exams.presentation.screen.takeExam.TakeExamCopticTarget
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.QuestionImagePreview
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.answer_hint
import teecclesia.designsystem.generated.resources.hide_hint
import teecclesia.designsystem.generated.resources.question_number
import teecclesia.designsystem.generated.resources.question_points_badge
import teecclesia.designsystem.generated.resources.show_hint

@Composable
fun TakeExamQuestionCard(
    displayIndex: Int,
    question: TakeExamQuestion,
    answerState: StudentQuestionAnswerState,
    blankIndices: List<Int>,
    isHintExpanded: Boolean,
    isCameraSupported: Boolean,
    isKidsVersion: Boolean,
    isRecordingThisQuestion: Boolean,
    audioState: ExamAudioState,
    isCopticKeyboardEnabled: Boolean,
    activeCopticTarget: TakeExamCopticTarget?,
    onToggleHint: () -> Unit,
    onClickZoomImage: (String) -> Unit,
    onSelectSingleOption: (Long) -> Unit,
    onToggleMultiOption: (Long) -> Unit,
    onSelectBoolean: (Boolean) -> Unit,
    onSelectMatchingLeft: (Long) -> Unit,
    onSelectMatchingRight: (String) -> Unit,
    onClearMatchingPair: (Long) -> Unit,
    onMoveOrderingItem: (Int, Int) -> Unit,
    onTextAnswerChange: (String) -> Unit,
    onBlankAnswerChange: (Int, String) -> Unit,
    onFocusTextAnswer: () -> Unit,
    onFocusBlankAnswer: (Int) -> Unit,
    onPickFile: () -> Unit,
    onCapturePhoto: () -> Unit,
    onPreviewFile: () -> Unit,
    onRemoveFile: () -> Unit,
    onStartAudioRecording: () -> Unit,
    onStopAudioRecording: () -> Unit,
    onToggleAudioPlayback: () -> Unit,
    onRemoveAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.question_number, displayIndex),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary
            )
            val scaledPoints = question.scaledPoints
            if (scaledPoints != null) {
                ExamTagBadge(
                    text = stringResource(
                        Res.string.question_points_badge,
                        scaledPoints.formatScore()
                    ),
                    color = Theme.colorScheme.primary
                )
            }
        }

        if (question.questionType != QuestionType.FILL_IN_THE_BLANK) {
            Text(
                text = question.questionText,
                style = Theme.typography.bodyLarge,
                color = Theme.colorScheme.onBackground
            )
        }

        val imageUrl = question.imageUrl
        if (!imageUrl.isNullOrBlank()) {
            QuestionImagePreview(
                imageUrl = imageUrl,
                onClickZoom = { onClickZoomImage(imageUrl) },
                onClickRemove = null
            )
        }

        val hint = question.hint
        if (!hint.isNullOrBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onToggleHint) {
                    Text(
                        text = stringResource(
                            if (isHintExpanded) Res.string.hide_hint else Res.string.show_hint
                        ),
                        style = Theme.typography.labelLarge,
                        color = Theme.colorScheme.primary
                    )
                }
                if (isHintExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Theme.colorScheme.surfaceVariant)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = hint,
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        when (question.questionType) {
            QuestionType.MULTIPLE_CHOICE_SINGLE -> McqAnswerInput(
                options = question.options,
                selectedOptionIds = answerState.selectedOptionIds,
                isMultiSelect = false,
                onSelectOption = onSelectSingleOption,
                onClickZoomImage = onClickZoomImage
            )

            QuestionType.MULTIPLE_CHOICE_MULTI -> McqAnswerInput(
                options = question.options,
                selectedOptionIds = answerState.selectedOptionIds,
                isMultiSelect = true,
                onSelectOption = onToggleMultiOption,
                onClickZoomImage = onClickZoomImage
            )

            QuestionType.TRUE_FALSE -> TrueFalseAnswerInput(
                selectedBoolean = answerState.selectedBoolean,
                onSelectBoolean = onSelectBoolean
            )

            QuestionType.MATCHING -> MatchingAnswerInput(
                leftItems = question.matchingLeftItems,
                rightItems = question.matchingRightItems,
                matchedPairs = answerState.matchedPairs,
                activeLeftId = answerState.activeMatchingLeftId,
                onSelectLeft = onSelectMatchingLeft,
                onSelectRight = onSelectMatchingRight,
                onClearPair = onClearMatchingPair
            )

            QuestionType.ORDERING -> OrderingAnswerInput(
                options = question.options,
                orderedOptionIds = answerState.orderedOptionIds,
                onMoveItem = onMoveOrderingItem
            )

            QuestionType.SHORT_ANSWER -> CustomTextField(
                value = answerState.text,
                onValueChange = onTextAnswerChange,
                labelText = stringResource(Res.string.answer_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .copticFocusTarget(
                        isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                        isActiveTarget = activeCopticTarget == TakeExamCopticTarget.TextAnswer(question.id),
                        onFocused = onFocusTextAnswer
                    )
            )

            QuestionType.FILL_IN_THE_BLANK -> FillBlankAnswerInput(
                questionId = question.id,
                questionText = question.questionText,
                blankIndices = blankIndices,
                blankAnswers = answerState.blankAnswers,
                isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                activeCopticTarget = activeCopticTarget,
                onBlankAnswerChange = onBlankAnswerChange,
                onFocusBlank = onFocusBlankAnswer
            )

            QuestionType.ESSAY -> CustomTextField(
                value = answerState.text,
                onValueChange = onTextAnswerChange,
                labelText = stringResource(Res.string.answer_hint),
                singleLine = false,
                minLines = 3,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .copticFocusTarget(
                        isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                        isActiveTarget = activeCopticTarget == TakeExamCopticTarget.TextAnswer(question.id),
                        onFocused = onFocusTextAnswer
                    )
            )

            QuestionType.FILE_UPLOAD -> FileUploadAnswerInput(
                answerState = answerState,
                allowedFileTypes = question.allowedFileTypes,
                isCameraSupported = isCameraSupported,
                onPickFile = onPickFile,
                onCapturePhoto = onCapturePhoto,
                onPreviewFile = onPreviewFile,
                onRemoveFile = onRemoveFile
            )

            QuestionType.AUDIO_RECORDING -> if (!isKidsVersion) {
                AudioRecordingAnswerInput(
                    audioKey = "take_audio_${question.id}",
                    answerState = answerState,
                    maxDurationSeconds = question.maxAudioDurationSeconds,
                    isRecordingThisQuestion = isRecordingThisQuestion,
                    audioState = audioState,
                    onStartRecording = onStartAudioRecording,
                    onStopRecording = onStopAudioRecording,
                    onTogglePlay = onToggleAudioPlayback,
                    onRemoveAudio = onRemoveAudio
                )
            }
        }
    }
}

@Preview
@Composable
private fun TakeExamQuestionCardPreview() {
    Theme {
        TakeExamQuestionCard(
            displayIndex = 1,
            question = TakeExamQuestion(
                id = 1L,
                questionType = QuestionType.ESSAY,
                questionText = "ما هي طقوس صلاة العشية؟",
                questionOrder = 1,
                scaledPoints = 5.0,
                hint = "تبدأ بصلاة الشكر",
                imageUrl = null,
                options = emptyList(),
                matchingLeftItems = emptyList(),
                matchingRightItems = emptyList(),
                blankCount = 0,
                allowedFileTypes = null,
                maxAudioDurationSeconds = null
            ),
            answerState = StudentQuestionAnswerState(),
            blankIndices = emptyList(),
            isHintExpanded = true,
            isCameraSupported = true,
            isKidsVersion = false,
            isRecordingThisQuestion = false,
            audioState = ExamAudioState(),
            isCopticKeyboardEnabled = false,
            activeCopticTarget = null,
            onToggleHint = {},
            onClickZoomImage = {},
            onSelectSingleOption = {},
            onToggleMultiOption = {},
            onSelectBoolean = {},
            onSelectMatchingLeft = {},
            onSelectMatchingRight = {},
            onClearMatchingPair = {},
            onMoveOrderingItem = { _, _ -> },
            onTextAnswerChange = {},
            onBlankAnswerChange = { _, _ -> },
            onFocusTextAnswer = {},
            onFocusBlankAnswer = {},
            onPickFile = {},
            onCapturePhoto = {},
            onPreviewFile = {},
            onRemoveFile = {},
            onStartAudioRecording = {},
            onStopAudioRecording = {},
            onToggleAudioPlayback = {},
            onRemoveAudio = {}
        )
    }
}
