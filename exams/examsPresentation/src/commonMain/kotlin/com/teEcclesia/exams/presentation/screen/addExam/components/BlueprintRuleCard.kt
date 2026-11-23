package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.screen.addExam.BlueprintRuleItem
import com.teEcclesia.exams.presentation.screen.addExam.RuleValidationStatus
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_difficulties
import teecclesia.designsystem.generated.resources.all_lessons
import teecclesia.designsystem.generated.resources.all_topics
import teecclesia.designsystem.generated.resources.all_types
import teecclesia.designsystem.generated.resources.available_in_bank
import teecclesia.designsystem.generated.resources.blueprint_rule_title
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.error_invalid_request
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_minus
import teecclesia.designsystem.generated.resources.ic_plus
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.insufficient_in_bank
import teecclesia.designsystem.generated.resources.lessons_count_badge
import teecclesia.designsystem.generated.resources.question_count_label

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintRuleCard(
    orderIndex: Int,
    rule: BlueprintRuleItem,
    validationStatus: RuleValidationStatus?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onClickTopic: () -> Unit,
    onClickLessons: () -> Unit,
    onClickType: () -> Unit,
    onClickDifficulty: () -> Unit,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasError = validationStatus != null &&
        (validationStatus.isInsufficient || validationStatus.isDuplicate)
    val borderColor = if (hasError) Theme.colorScheme.error else Theme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "#$orderIndex • ${stringResource(Res.string.blueprint_rule_title)}",
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = rule.topic != null,
                onClick = onClickTopic,
                label = {
                    Text(
                        text = rule.topic?.name ?: stringResource(Res.string.all_topics),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )
            if (rule.topic != null && rule.topic.lessons.isNotEmpty()) {
                val lessonChipText = when (rule.selectedLessons.size) {
                    0 -> stringResource(Res.string.all_lessons)
                    1 -> {
                        val single = rule.selectedLessons.first()
                        formatLessonLabel(single.lessonNumber, single.title)
                    }

                    else -> stringResource(Res.string.lessons_count_badge, rule.selectedLessons.size)
                }
                FilterChip(
                    selected = rule.selectedLessons.isNotEmpty(),
                    onClick = onClickLessons,
                    label = {
                        Text(
                            text = lessonChipText,
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    }
                )
            }
            FilterChip(
                selected = rule.questionType != null,
                onClick = onClickType,
                label = {
                    Text(
                        text = stringResource(rule.questionType?.toLabelResource() ?: Res.string.all_types),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )
            FilterChip(
                selected = rule.difficulty != null,
                onClick = onClickDifficulty,
                label = {
                    Text(
                        text = stringResource(rule.difficulty?.toLabelResource() ?: Res.string.all_difficulties),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )
        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.question_count_label),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Theme.colorScheme.surfaceVariant)
                        .clickableNoRipple {
                            if (rule.questionCount > 1) onCountChange(rule.questionCount - 1)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_minus),
                        contentDescription = null,
                        tint = if (rule.questionCount > 1) {
                            Theme.colorScheme.onBackground
                        } else {
                            Theme.colorScheme.outline
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = rule.questionCount.toString(),
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Theme.colorScheme.surfaceVariant)
                        .clickableNoRipple { onCountChange(rule.questionCount + 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_plus),
                        contentDescription = null,
                        tint = Theme.colorScheme.onBackground,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (validationStatus != null) {
                val badgeText = when {
                    validationStatus.isDuplicate -> stringResource(Res.string.error_invalid_request)
                    validationStatus.isInsufficient -> stringResource(
                        Res.string.insufficient_in_bank,
                        validationStatus.availableCount
                    )

                    else -> stringResource(
                        Res.string.available_in_bank,
                        validationStatus.availableCount
                    )
                }
                ExamTagBadge(
                    text = badgeText,
                    color = if (hasError) Theme.colorScheme.error else Theme.colorScheme.primary
                )
            }
        }
    }
}

@Preview
@Composable
private fun BlueprintRuleCardPreview() {
    Theme {
        BlueprintRuleCard(
            orderIndex = 1,
            rule = BlueprintRuleItem(
                localId = 1,
                topic = QuestionTopic(id = 1L, levelId = 1L, name = "طقس", lessons = emptyList()),
                selectedLessons = emptyList(),
                questionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
                difficulty = QuestionDifficulty.MEDIUM,
                questionCount = 2
            ),
            validationStatus = RuleValidationStatus(
                availableCount = 5,
                isInsufficient = false,
                isDuplicate = false
            ),
            canMoveUp = false,
            canMoveDown = true,
            onMoveUp = {},
            onMoveDown = {},
            onDelete = {},
            onClickTopic = {},
            onClickLessons = {},
            onClickType = {},
            onClickDifficulty = {},
            onCountChange = {}
        )
    }
}
