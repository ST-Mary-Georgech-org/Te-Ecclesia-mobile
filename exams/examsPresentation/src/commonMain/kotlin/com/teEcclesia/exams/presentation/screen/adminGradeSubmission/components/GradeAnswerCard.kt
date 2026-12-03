package com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.formatFileSize
import com.teEcclesia.exams.domain.model.AdminAnswerOptionReview
import com.teEcclesia.exams.domain.model.AdminSubmissionAnswerDetail
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.AnswerGradeDraft
import com.teEcclesia.exams.presentation.shared.components.ExamAudioPlayerCard
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.QuestionImagePreview
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.toBadgeColor
import com.teEcclesia.exams.presentation.shared.mapper.toColor
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.answer_false
import teecclesia.designsystem.generated.resources.answer_true
import teecclesia.designsystem.generated.resources.blank_number_label
import teecclesia.designsystem.generated.resources.error_invalid_request
import teecclesia.designsystem.generated.resources.grader_feedback_hint
import teecclesia.designsystem.generated.resources.model_answer_label
import teecclesia.designsystem.generated.resources.no_file_uploaded
import teecclesia.designsystem.generated.resources.not_specified
import teecclesia.designsystem.generated.resources.open_file
import teecclesia.designsystem.generated.resources.override_grade
import teecclesia.designsystem.generated.resources.points_earned_label
import teecclesia.designsystem.generated.resources.points_full
import teecclesia.designsystem.generated.resources.points_half
import teecclesia.designsystem.generated.resources.points_zero
import teecclesia.designsystem.generated.resources.question_number
import teecclesia.designsystem.generated.resources.score_out_of
import teecclesia.designsystem.generated.resources.student_answer_label

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeAnswerCard(
    answer: AdminSubmissionAnswerDetail,
    draft: AnswerGradeDraft,
    isOutOfRange: Boolean,
    isArchived: Boolean,
    audioState: ExamAudioState,
    onEnableOverride: () -> Unit,
    onEarnedPointsChange: (String) -> Unit,
    onQuickScore: (Double) -> Unit,
    onFeedbackChange: (String) -> Unit,
    onClickZoomImage: (String) -> Unit,
    onClickOpenFile: (String, String?) -> Unit,
    onToggleAudioUrl: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(
                1.dp,
                if (isOutOfRange) Theme.colorScheme.error else Theme.colorScheme.outlineVariant,
                RoundedCornerShape(12.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.question_number, answer.questionOrder),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary
            )
            ExamTagBadge(
                text = stringResource(answer.gradingStatus.toLabelResource()),
                color = answer.gradingStatus.toBadgeColor(Theme.colorScheme)
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(answer.questionType.toLabelResource()),
                color = Theme.colorScheme.primary
            )
            ExamTagBadge(
                text = stringResource(answer.difficulty.toLabelResource()),
                color = answer.difficulty.toColor(Theme.colorScheme)
            )
            val earnedPoints = answer.earnedPoints
            if (earnedPoints != null) {
                ExamTagBadge(
                    text = stringResource(
                        Res.string.score_out_of,
                        earnedPoints.formatScore(),
                        answer.maxPoints.formatScore()
                    ),
                    color = Theme.colorScheme.secondary
                )
            }
        }

        Text(
            text = answer.questionText,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground
        )

        val qImgUrl = answer.questionImageUrl
        if (!qImgUrl.isNullOrBlank()) {
            QuestionImagePreview(
                imageUrl = qImgUrl,
                onClickZoom = { onClickZoomImage(qImgUrl) },
                onClickRemove = null
            )
        }

        StudentAnswerBreakdownSection(
            answer = answer,
            audioState = audioState,
            onClickOpenFile = onClickOpenFile,
            onToggleAudioUrl = onToggleAudioUrl
        )

        if (!isArchived) {
            if (!draft.isEditingOverride) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.override_grade),
                    onClick = onEnableOverride
                )
            } else {
                GradeScoringSection(
                    maxPoints = answer.maxPoints,
                    draft = draft,
                    isOutOfRange = isOutOfRange,
                    onEarnedPointsChange = onEarnedPointsChange,
                    onQuickScore = onQuickScore,
                    onFeedbackChange = onFeedbackChange
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentAnswerBreakdownSection(
    answer: AdminSubmissionAnswerDetail,
    audioState: ExamAudioState,
    onClickOpenFile: (String, String?) -> Unit,
    onToggleAudioUrl: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Theme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.student_answer_label),
            style = Theme.typography.labelLarge,
            color = Theme.colorScheme.primary
        )

        when (answer.questionType) {
            QuestionType.MULTIPLE_CHOICE_SINGLE,
            QuestionType.MULTIPLE_CHOICE_MULTI -> {
                answer.options.forEach { opt ->
                    ReviewOptionRow(option = opt)
                }
            }

            QuestionType.TRUE_FALSE -> {
                val studentText = when (answer.studentSelectedBoolean) {
                    true -> stringResource(Res.string.answer_true)
                    false -> stringResource(Res.string.answer_false)
                    null -> stringResource(Res.string.not_specified)
                }
                Text(
                    text = studentText,
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground
                )
                val correctBoolean = answer.correctBoolean
                if (correctBoolean != null) {
                    Text(
                        text = "${stringResource(Res.string.model_answer_label)}: ${
                            stringResource(
                                if (correctBoolean) Res.string.answer_true else Res.string.answer_false
                            )
                        }",
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.primary
                    )
                }
            }

            QuestionType.MATCHING -> {
                answer.options.forEach { opt ->
                    val statusColor = when (opt.isItemCorrect) {
                        true -> Theme.colorScheme.primary
                        false -> Theme.colorScheme.error
                        null -> Theme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Theme.colorScheme.surface)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${opt.optionText} → ${opt.studentMatchedText ?: stringResource(Res.string.not_specified)}",
                            style = Theme.typography.bodyMedium,
                            color = statusColor
                        )
                        if (!opt.matchText.isNullOrBlank()) {
                            Text(
                                text = "${stringResource(Res.string.model_answer_label)}: ${opt.matchText}",
                                style = Theme.typography.bodySmall,
                                color = Theme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            QuestionType.ORDERING -> {
                answer.options.forEach { opt ->
                    val statusColor = when (opt.isItemCorrect) {
                        true -> Theme.colorScheme.primary
                        false -> Theme.colorScheme.error
                        null -> Theme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = "#${opt.studentOrder ?: "-"} (✓ #${opt.correctOrder ?: "-"}) • ${opt.optionText}",
                        style = Theme.typography.bodyMedium,
                        color = statusColor
                    )
                }
            }

            QuestionType.SHORT_ANSWER,
            QuestionType.ESSAY -> {
                Text(
                    text = answer.studentAnswerText ?: stringResource(Res.string.not_specified),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground
                )
                if (answer.acceptedAnswers.isNotEmpty()) {
                    Text(
                        text = "${stringResource(Res.string.model_answer_label)}: ${
                            answer.acceptedAnswers.joinToString(", ")
                        }",
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.primary
                    )
                }
            }

            QuestionType.FILL_IN_THE_BLANK -> {
                answer.blankReviews.forEach { blank ->
                    val color = when (blank.isItemCorrect) {
                        true -> Theme.colorScheme.primary
                        false -> Theme.colorScheme.error
                        null -> Theme.colorScheme.onBackground
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Theme.colorScheme.surface)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${stringResource(Res.string.blank_number_label, blank.blankIndex)}: ${
                                blank.studentText.ifBlank { stringResource(Res.string.not_specified) }
                            }",
                            style = Theme.typography.bodyMedium,
                            color = color
                        )
                        if (blank.acceptedAnswers.isNotEmpty()) {
                            Text(
                                text = "${stringResource(Res.string.model_answer_label)}: ${
                                    blank.acceptedAnswers.joinToString(", ")
                                }",
                                style = Theme.typography.bodySmall,
                                color = Theme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            QuestionType.FILE_UPLOAD -> {
                val url = answer.fileUrl
                if (url.isNullOrBlank()) {
                    Text(
                        text = stringResource(Res.string.no_file_uploaded),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.error
                    )
                } else {
                    val fileSizeLabel = answer.fileSizeBytes?.let { formatFileSize(it) }.orEmpty()
                    Text(
                        text = listOfNotNull(answer.fileName, fileSizeLabel.ifBlank { null })
                            .joinToString(" • "),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onBackground
                    )
                    AppButton(
                        type = AppButtonType.Primary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.open_file),
                        onClick = { onClickOpenFile(url, answer.fileMimeType) }
                    )
                }
            }

            QuestionType.AUDIO_RECORDING -> {
                val url = answer.fileUrl
                if (url.isNullOrBlank()) {
                    Text(
                        text = stringResource(Res.string.no_file_uploaded),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.error
                    )
                } else {
                    val key = "grade_audio_${answer.answerId}"
                    ExamAudioPlayerCard(
                        audioKey = key,
                        durationSeconds = answer.audioDurationSeconds ?: 0,
                        audioState = audioState,
                        onTogglePlay = { onToggleAudioUrl(key, url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewOptionRow(
    option: AdminAnswerOptionReview
) {
    val bgColor = when {
        option.wasSelectedByStudent && option.isCorrectOption -> {
            Theme.colorScheme.primary.copy(alpha = 0.14f)
        }
        option.wasSelectedByStudent && !option.isCorrectOption -> {
            Theme.colorScheme.error.copy(alpha = 0.14f)
        }
        option.isCorrectOption -> Theme.colorScheme.secondary.copy(alpha = 0.12f)
        else -> Theme.colorScheme.surface
    }
    val textColor = when {
        option.wasSelectedByStudent && !option.isCorrectOption -> Theme.colorScheme.error
        option.isCorrectOption -> Theme.colorScheme.primary
        else -> Theme.colorScheme.onBackground
    }
    val marker = when {
        option.wasSelectedByStudent && option.isCorrectOption -> "✓ "
        option.wasSelectedByStudent -> "✗ "
        option.isCorrectOption -> "(✓) "
        else -> ""
    }

    Text(
        text = "$marker${option.optionText}",
        style = Theme.typography.bodyMedium,
        color = textColor,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Composable
private fun GradeScoringSection(
    maxPoints: Double,
    draft: AnswerGradeDraft,
    isOutOfRange: Boolean,
    onEarnedPointsChange: (String) -> Unit,
    onQuickScore: (Double) -> Unit,
    onFeedbackChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.points_zero),
                onClick = { onQuickScore(0.0) },
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.points_half),
                onClick = { onQuickScore(maxPoints / 2.0) },
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.points_full),
                onClick = { onQuickScore(maxPoints) },
                modifier = Modifier.weight(1f)
            )
        }

        CustomTextField(
            value = draft.earnedPointsText,
            onValueChange = onEarnedPointsChange,
            labelText = stringResource(Res.string.points_earned_label, maxPoints.formatScore()),
            errorText = if (isOutOfRange) stringResource(Res.string.error_invalid_request) else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        CustomTextField(
            value = draft.feedback,
            onValueChange = onFeedbackChange,
            labelText = stringResource(Res.string.grader_feedback_hint),
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun GradeAnswerCardPreview() {
    Theme {
        GradeAnswerCard(
            answer = AdminSubmissionAnswerDetail(
                answerId = 1L,
                questionId = 10L,
                questionOrder = 1,
                questionType = QuestionType.ESSAY,
                difficulty = QuestionDifficulty.MEDIUM,
                questionText = "اشرح معاني صلاة باكر باختصار",
                questionImageUrl = null,
                maxPoints = 5.0,
                isAutoGraded = false,
                gradingStatus = AnswerGradingStatus.PENDING_MANUAL_REVIEW,
                isCorrect = null,
                earnedPoints = null,
                graderFeedback = null,
                studentAnswerText = "هي صلاة الشكر والتسبيح في بداية اليوم",
                studentSelectedBoolean = null,
                correctBoolean = null,
                acceptedAnswers = emptyList(),
                options = emptyList(),
                blankReviews = emptyList(),
                fileUrl = null,
                fileName = null,
                fileMimeType = null,
                fileSizeBytes = null,
                audioDurationSeconds = null
            ),
            draft = AnswerGradeDraft(
                earnedPointsText = "4",
                feedback = "أحسنت",
                isEditingOverride = true
            ),
            isOutOfRange = false,
            isArchived = false,
            audioState = ExamAudioState(),
            onEnableOverride = {},
            onEarnedPointsChange = {},
            onQuickScore = {},
            onFeedbackChange = {},
            onClickZoomImage = {},
            onClickOpenFile = { _, _ -> },
            onToggleAudioUrl = { _, _ -> }
        )
    }
}
