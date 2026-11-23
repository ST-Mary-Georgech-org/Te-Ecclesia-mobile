package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.TakeExamOption
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ordering_instruction

@Composable
fun OrderingAnswerInput(
    options: List<TakeExamOption>,
    orderedOptionIds: List<Long>,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val optionsById = options.associateBy { it.id }
    val orderedItems = orderedOptionIds.mapNotNull { optionsById[it] }
        .ifEmpty { options }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.ordering_instruction),
            style = Theme.typography.bodySmall,
            color = Theme.colorScheme.primary
        )

        orderedItems.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.background)
                    .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${index + 1}.",
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.primary
                )

                Text(
                    text = item.optionText,
                    style = Theme.typography.bodyLarge,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )

                if (index > 0) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = Theme.colorScheme.primary,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = 180f }
                            .clickableNoRipple { onMoveUp(index) }
                    )
                }

                if (index < orderedItems.lastIndex) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = Theme.colorScheme.primary,
                        modifier = Modifier
                            .size(22.dp)
                            .clickableNoRipple { onMoveDown(index) }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun OrderingAnswerInputPreview() {
    Theme {
        OrderingAnswerInput(
            options = listOf(
                TakeExamOption(id = 1L, optionText = "صلاة باكر", imageUrl = null),
                TakeExamOption(id = 2L, optionText = "تقديم الحمل", imageUrl = null),
                TakeExamOption(id = 3L, optionText = "الإنجيل", imageUrl = null)
            ),
            orderedOptionIds = listOf(2L, 1L, 3L),
            onMoveUp = {},
            onMoveDown = {}
        )
    }
}
