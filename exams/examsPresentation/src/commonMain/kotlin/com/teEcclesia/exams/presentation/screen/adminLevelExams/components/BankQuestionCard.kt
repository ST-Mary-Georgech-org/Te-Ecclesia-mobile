package com.teEcclesia.exams.presentation.screen.adminLevelExams.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.toColor
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.badge_adults_only
import teecclesia.designsystem.generated.resources.badge_auto_graded
import teecclesia.designsystem.generated.resources.badge_manual_graded
import teecclesia.designsystem.generated.resources.delete_question
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.ic_edit
import teecclesia.designsystem.generated.resources.ic_gallery
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.question_points_badge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BankQuestionCard(
    question: AdminBankQuestionSummary,
    onClickEdit: () -> Unit,
    onClickDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickableNoRipple(onClick = onClickEdit)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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
            if (!question.topicName.isNullOrBlank()) {
                ExamTagBadge(
                    text = question.topicName.orEmpty(),
                    color = Theme.colorScheme.secondary
                )
            }
            val lessonNumber = question.lessonNumber
            if (lessonNumber != null) {
                ExamTagBadge(
                    text = formatLessonLabel(lessonNumber, question.lessonTitle),
                    color = Theme.colorScheme.secondary
                )
            }
            ExamTagBadge(
                text = stringResource(
                    if (question.isAutoGraded) {
                        Res.string.badge_auto_graded
                    } else {
                        Res.string.badge_manual_graded
                    }
                ),
                color = Theme.colorScheme.onSurfaceVariant
            )
            if (question.questionType == QuestionType.AUDIO_RECORDING) {
                ExamTagBadge(
                    text = stringResource(Res.string.badge_adults_only),
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        Text(
            text = question.questionText,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExamTagBadge(
                text = stringResource(
                    Res.string.question_points_badge,
                    question.basePoints.formatScore()
                ),
                color = Theme.colorScheme.primary
            )
            if (question.hasImage) {
                Icon(
                    painter = painterResource(Res.drawable.ic_gallery),
                    contentDescription = null,
                    tint = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(Res.drawable.ic_edit),
                contentDescription = stringResource(Res.string.edit),
                tint = Theme.colorScheme.primary,
                modifier = Modifier
                    .size(20.dp)
                    .clickableNoRipple(onClick = onClickEdit)
            )
            Icon(
                painter = painterResource(Res.drawable.ic_trash),
                contentDescription = stringResource(Res.string.delete_question),
                tint = Theme.colorScheme.error,
                modifier = Modifier
                    .size(20.dp)
                    .clickableNoRipple(onClick = onClickDelete)
            )
        }
    }
}

@Preview
@Composable
private fun BankQuestionCardPreview() {
    Theme {
        BankQuestionCard(
            question = AdminBankQuestionSummary(
                id = 1L,
                levelId = 1L,
                topicId = 1L,
                topicName = "طقس",
                lessonId = null,
                lessonNumber = null,
                lessonTitle = null,
                questionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
                difficulty = QuestionDifficulty.MEDIUM,
                questionText = "متى تُصلّى صلاة السجدة؟",
                basePoints = 2.0,
                isAutoGraded = true,
                hasImage = true,
                hasHint = false,
                version = 1,
                createdAt = LocalDateTime(LocalDate(2026, 11, 20), LocalTime(10, 0))
            ),
            onClickEdit = {},
            onClickDelete = {}
        )
    }
}
