package com.teEcclesia.exams.presentation.screen.studentExamResult.components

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.formatFileSize
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.StudentResultOptionReview
import com.teEcclesia.exams.domain.model.StudentResultQuestionReview
import com.teEcclesia.exams.presentation.audio.ExamAudioState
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
import teecclesia.designsystem.generated.resources.grader_feedback_label
import teecclesia.designsystem.generated.resources.model_answer_label
import teecclesia.designsystem.generated.resources.no_file_uploaded
import teecclesia.designsystem.generated.resources.not_specified
import teecclesia.designsystem.generated.resources.open_file
import teecclesia.designsystem.generated.resources.question_number
import teecclesia.designsystem.generated.resources.score_out_of
import teecclesia.designsystem.generated.resources.student_answer_label

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentResultQuestionCard(
    question: StudentResultQuestionReview,
    showCorrectAnswers: Boolean,
    audioState: ExamAudioState,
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
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.question_number, question.questionOrder),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary
            )
            ExamTagBadge(
                text = stringResource(question.gradingStatus.toLabelResource()),
                color = question.gradingStatus.toBadgeColor(Theme.colorScheme)
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(question.questionType.toLabelResource()),
                color = Theme.colorScheme.primary
            )
            ExamTagBadge(
                text = stringResource(question.difficulty.toLabelResource()),
                color = question.difficulty.toColor(Theme.colorScheme)
            )
            val earnedPoints = question.earnedPoints
            if (earnedPoints != null) {
                ExamTagBadge(
                    text = stringResource(
                        Res.string.score_out_of,
                        earnedPoints.formatScore(),
                        question.maxPoints.formatScore()
                    ),
                    color = if (question.isCorrect == false) Theme.colorScheme.error else Theme.colorScheme.secondary
                )
            }
        }

        Text(
            text = question.questionText,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground
        )

        val qImgUrl = question.questionImageUrl
        if (!qImgUrl.isNullOrBlank()) {
            QuestionImagePreview(
                imageUrl = qImgUrl,
                onClickZoom = { onClickZoomImage(qImgUrl) },
                onClickRemove = null
            )
        }

        StudentResultAnswerBreakdown(
            question = question,
            showCorrectAnswers = showCorrectAnswers,
            audioState = audioState,
            onClickOpenFile = onClickOpenFile,
            onToggleAudioUrl = onToggleAudioUrl
        )

        val feedback = question.graderFeedback
        if (!feedback.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Theme.colorScheme.primary.copy(alpha = 0.08f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(Res.string.grader_feedback_label),
                    style = Theme.typography.labelMedium,
                    color = Theme.colorScheme.primary
                )
                Text(
                    text = feedback,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun StudentResultAnswerBreakdown(
    question: StudentResultQuestionReview,
    showCorrectAnswers: Boolean,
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

        when (question.questionType) {
            QuestionType.MULTIPLE_CHOICE_SINGLE,
            QuestionType.MULTIPLE_CHOICE_MULTI -> {
                question.options.forEach { opt ->
                    StudentResultOptionRow(
                        option = opt,
                        showCorrectAnswers = showCorrectAnswers
                    )
                }
            }

            QuestionType.TRUE_FALSE -> {
                val studentText = when (question.studentSelectedBoolean) {
                    true -> stringResource(Res.string.answer_true)
                    false -> stringResource(Res.string.answer_false)
                    null -> stringResource(Res.string.not_specified)
                }
                Text(
                    text = studentText,
                    style = Theme.typography.bodyMedium,
                    color = when (question.isCorrect) {
                        true -> Theme.colorScheme.primary
                        false -> Theme.colorScheme.error
                        null -> Theme.colorScheme.onBackground
                    }
                )
                val correctBoolean = question.correctBoolean
                if (showCorrectAnswers && correctBoolean != null) {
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
                question.options.forEach { opt ->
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
                        if (showCorrectAnswers && !opt.matchText.isNullOrBlank()) {
                            Text(
                                text = "${stringResource(Res.string.model_answer_label)}: ${opt.matchText}",
                                style = Theme.typography.bodySmall,
                                color = Theme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            QuestionType.ORDERING -> {
                question.options.forEach { opt ->
                    val statusColor = when (opt.isItemCorrect) {
                        true -> Theme.colorScheme.primary
                        false -> Theme.colorScheme.error
                        null -> Theme.colorScheme.onSurfaceVariant
                    }
                    val orderPrefix = if (showCorrectAnswers && opt.correctOrder != null) {
                        "#${opt.studentOrder ?: "-"} (✓ #${opt.correctOrder})"
                    } else {
                        "#${opt.studentOrder ?: "-"}"
                    }
                    Text(
                        text = "$orderPrefix • ${opt.optionText}",
                        style = Theme.typography.bodyMedium,
                        color = statusColor
                    )
                }
            }

            QuestionType.SHORT_ANSWER,
            QuestionType.ESSAY -> {
                Text(
                    text = question.studentAnswerText ?: stringResource(Res.string.not_specified),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground
                )
                if (showCorrectAnswers && question.acceptedAnswers.isNotEmpty()) {
                    Text(
                        text = "${stringResource(Res.string.model_answer_label)}: ${
                            question.acceptedAnswers.joinToString(", ")
                        }",
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.primary
                    )
                }
            }

            QuestionType.FILL_IN_THE_BLANK -> {
                question.blankReviews.forEach { blank ->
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
                        if (showCorrectAnswers && blank.acceptedAnswers.isNotEmpty()) {
                            Text(
                                text = "${stringResource(Res.string.model_answer_label)}: ${
                                    blank.acceptedAnswers.joinToString(", ")
                                }",
                                style = Theme.typography.bodySmall,
                                color = Theme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            QuestionType.FILE_UPLOAD -> {
                val url = question.fileUrl
                if (url.isNullOrBlank()) {
                    Text(
                        text = stringResource(Res.string.no_file_uploaded),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.error
                    )
                } else {
                    val fileSizeLabel = question.fileSizeBytes?.let { formatFileSize(it) }.orEmpty()
                    Text(
                        text = listOfNotNull(question.fileName, fileSizeLabel.ifBlank { null })
                            .joinToString(" • "),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onBackground
                    )
                    AppButton(
                        type = AppButtonType.Primary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.open_file),
                        onClick = { onClickOpenFile(url, question.fileMimeType) }
                    )
                }
            }

            QuestionType.AUDIO_RECORDING -> {
                val url = question.fileUrl
                if (url.isNullOrBlank()) {
                    Text(
                        text = stringResource(Res.string.no_file_uploaded),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.error
                    )
                } else {
                    val key = "student_result_audio_${question.questionId}"
                    ExamAudioPlayerCard(
                        audioKey = key,
                        durationSeconds = question.audioDurationSeconds ?: 0,
                        audioState = audioState,
                        onTogglePlay = { onToggleAudioUrl(key, url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentResultOptionRow(
    option: StudentResultOptionReview,
    showCorrectAnswers: Boolean
) {
    val isCorrect = showCorrectAnswers && option.isCorrectOption == true
    val bgColor = when {
        showCorrectAnswers && option.wasSelectedByStudent && option.isCorrectOption == true -> {
            Theme.colorScheme.primary.copy(alpha = 0.14f)
        }
        showCorrectAnswers && option.wasSelectedByStudent && option.isCorrectOption == false -> {
            Theme.colorScheme.error.copy(alpha = 0.14f)
        }
        isCorrect -> Theme.colorScheme.secondary.copy(alpha = 0.12f)
        option.wasSelectedByStudent && option.isItemCorrect == false -> {
            Theme.colorScheme.error.copy(alpha = 0.14f)
        }
        option.wasSelectedByStudent -> Theme.colorScheme.primary.copy(alpha = 0.14f)
        else -> Theme.colorScheme.surface
    }
    val textColor = when {
        option.wasSelectedByStudent && (option.isCorrectOption == false || option.isItemCorrect == false) -> {
            Theme.colorScheme.error
        }
        isCorrect || option.wasSelectedByStudent -> Theme.colorScheme.primary
        else -> Theme.colorScheme.onBackground
    }
    val marker = when {
        showCorrectAnswers && option.wasSelectedByStudent && option.isCorrectOption == true -> "✓ "
        showCorrectAnswers && option.wasSelectedByStudent && option.isCorrectOption == false -> "✗ "
        isCorrect -> "(✓) "
        option.wasSelectedByStudent -> "• "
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
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}

@Preview
@Composable
private fun StudentResultQuestionCardPreview() {
    Theme {
        StudentResultQuestionCard(
            question = StudentResultQuestionReview(
                questionId = 1L,
                questionOrder = 1,
                questionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
                difficulty = QuestionDifficulty.EASY,
                questionText = "Which hymn is chanted during the Liturgy of the Word?",
                questionImageUrl = null,
                maxPoints = 2.0,
                gradingStatus = AnswerGradingStatus.AUTO_GRADED,
                isCorrect = true,
                earnedPoints = 2.0,
                graderFeedback = "Correct!",
                studentAnswerText = null,
                studentSelectedBoolean = null,
                correctBoolean = null,
                acceptedAnswers = emptyList(),
                options = listOf(
                    StudentResultOptionReview(
                        id = 1L,
                        optionText = "Tenouosht",
                        matchText = null,
                        correctOrder = null,
                        isCorrectOption = true,
                        wasSelectedByStudent = true,
                        studentMatchedText = null,
                        studentOrder = null,
                        isItemCorrect = true
                    ),
                    StudentResultOptionReview(
                        id = 2L,
                        optionText = "Golgotha",
                        matchText = null,
                        correctOrder = null,
                        isCorrectOption = false,
                        wasSelectedByStudent = false,
                        studentMatchedText = null,
                        studentOrder = null,
                        isItemCorrect = null
                    )
                ),
                blankReviews = emptyList(),
                fileUrl = null,
                fileName = null,
                fileMimeType = null,
                fileSizeBytes = null,
                audioDurationSeconds = null
            ),
            showCorrectAnswers = true,
            audioState = ExamAudioState(),
            onClickZoomImage = {},
            onClickOpenFile = { _, _ -> },
            onToggleAudioUrl = { _, _ -> }
        )
    }
}
