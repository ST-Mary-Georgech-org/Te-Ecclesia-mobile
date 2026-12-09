package com.teEcclesia.exams.presentation.screen.adminImportQuestions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionOptionParam
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.new_lesson_badge
import teecclesia.designsystem.generated.resources.new_topic_badge
import teecclesia.designsystem.generated.resources.question_points_badge
import teecclesia.designsystem.generated.resources.remove
import teecclesia.designsystem.generated.resources.row_number_badge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportQuestionPreviewCard(
    item: ParsedImportQuestionItem,
    onClickEdit: () -> Unit,
    onClickRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (item.valid) {
        Theme.colorScheme.outlineVariant
    } else {
        Theme.colorScheme.error
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(Res.string.row_number_badge, item.rowNumber),
                color = if (item.valid) Theme.colorScheme.primary else Theme.colorScheme.error
            )
            item.questionType?.let { type ->
                ExamTagBadge(
                    text = stringResource(type.toLabelResource()),
                    color = Theme.colorScheme.secondary
                )
            }
            item.difficulty?.let { difficulty ->
                ExamTagBadge(
                    text = stringResource(difficulty.toLabelResource()),
                    color = Theme.colorScheme.tertiary
                )
            }
            ExamTagBadge(
                text = stringResource(Res.string.question_points_badge, item.basePoints.formatScore()),
                color = Theme.colorScheme.primary
            )
            if (item.isNewTopic) {
                ExamTagBadge(
                    text = stringResource(Res.string.new_topic_badge),
                    color = Theme.colorScheme.tertiary
                )
            }
            if (item.isNewLesson) {
                ExamTagBadge(
                    text = stringResource(Res.string.new_lesson_badge),
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        val topicName = item.topicName
        if (!topicName.isNullOrBlank() || item.lessonNumber != null) {
            Spacer(modifier = Modifier.height(6.dp))
            val lessonLabel = item.lessonNumber?.let { num ->
                formatLessonLabel(num, item.lessonTitle)
            }.orEmpty()
            val locationText = listOfNotNull(
                topicName?.takeIf { it.isNotBlank() },
                lessonLabel.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            Text(
                text = locationText,
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.questionText,
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onBackground
        )

        if (item.options.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.options.forEach { option ->
                val optionLine = if (!option.matchText.isNullOrBlank()) {
                    "• ${option.optionText} -> ${option.matchText}"
                } else if (option.isCorrect) {
                    "✓ ${option.optionText}"
                } else {
                    "• ${option.optionText}"
                }
                Text(
                    text = optionLine,
                    style = Theme.typography.bodySmall,
                    color = if (option.isCorrect) Theme.colorScheme.primary else Theme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (item.acceptedAnswers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.acceptedAnswers.joinToString(" | ") { it.acceptedText },
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.primary
            )
        }

        if (item.errors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            item.errors.forEach { error ->
                Text(
                    text = error,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.error
                )
            }
        }

        if (item.warnings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.warnings.forEach { warning ->
                Text(
                    text = warning,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.edit),
                onClick = onClickEdit,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.remove),
                onClick = onClickRemove,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun ImportQuestionPreviewCardPreview() {
    Theme {
        ImportQuestionPreviewCard(
            item = ParsedImportQuestionItem(
                rowNumber = 2,
                topicId = null,
                topicName = "الطقس",
                lessonId = null,
                lessonNumber = 1,
                lessonTitle = "مقدمة",
                isNewTopic = true,
                isNewLesson = true,
                questionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
                difficulty = QuestionDifficulty.EASY,
                questionText = "ما هو لون الستائر في عيد القيامة؟",
                basePoints = 2.0,
                hint = null,
                isAutoGraded = true,
                shuffleOptions = true,
                allowPartialCredit = false,
                correctBoolean = null,
                caseSensitive = false,
                normalizeArabic = true,
                normalizeCopticDiacritics = false,
                allowedFileTypes = null,
                maxAudioDurationSeconds = null,
                options = listOf(
                    SaveBankQuestionOptionParam("أبيض", null, null, 1, null, true),
                    SaveBankQuestionOptionParam("أسود", null, null, 2, null, false)
                ),
                acceptedAnswers = emptyList(),
                valid = true,
                errors = emptyList(),
                warnings = emptyList()
            ),
            onClickEdit = {},
            onClickRemove = {}
        )
    }
}
