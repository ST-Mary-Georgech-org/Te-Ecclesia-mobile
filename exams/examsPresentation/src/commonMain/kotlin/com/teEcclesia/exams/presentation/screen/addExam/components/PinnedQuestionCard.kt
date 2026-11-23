package com.teEcclesia.exams.presentation.screen.addExam.components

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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.teEcclesia.exams.presentation.shared.mapper.toColor
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.badge_pinned
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_trash

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PinnedQuestionCard(
    orderIndex: Int,
    question: AdminBankQuestionSummary,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "#$orderIndex",
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary
            )
            ExamTagBadge(
                text = stringResource(Res.string.badge_pinned),
                color = Theme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.weight(1f))
            if (canMoveUp) {
                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_down),
                    contentDescription = null,
                    tint = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = 180f }
                        .clickableNoRipple(onClick = onMoveUp)
                )
            }
            if (canMoveDown) {
                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_down),
                    contentDescription = null,
                    tint = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .clickableNoRipple(onClick = onMoveDown)
                )
            }
            Icon(
                painter = painterResource(Res.drawable.ic_trash),
                contentDescription = stringResource(Res.string.delete),
                tint = Theme.colorScheme.error,
                modifier = Modifier
                    .size(18.dp)
                    .clickableNoRipple(onClick = onDelete)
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
            if (!question.topicName.isNullOrBlank()) {
                ExamTagBadge(
                    text = question.topicName.orEmpty(),
                    color = Theme.colorScheme.secondary
                )
            }
        }

        Text(
            text = question.questionText,
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun PinnedQuestionCardPreview() {
    Theme {
        PinnedQuestionCard(
            orderIndex = 2,
            question = AdminBankQuestionSummary(
                id = 1L,
                levelId = 1L,
                topicId = 1L,
                topicName = "ألحان",
                lessonId = null,
                lessonNumber = null,
                lessonTitle = null,
                questionType = QuestionType.ESSAY,
                difficulty = QuestionDifficulty.HARD,
                questionText = "اشرح معنى لحن إفلوجيمينوس ومتى يُقال",
                basePoints = 5.0,
                isAutoGraded = false,
                hasImage = false,
                hasHint = false,
                version = 1,
                createdAt = LocalDateTime(LocalDate(2026, 11, 20), LocalTime(10, 0))
            ),
            canMoveUp = true,
            canMoveDown = false,
            onMoveUp = {},
            onMoveDown = {},
            onDelete = {}
        )
    }
}
