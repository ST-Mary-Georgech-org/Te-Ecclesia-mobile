package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.TakeExamMatchingRightItem
import com.teEcclesia.exams.domain.model.TakeExamOption
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.matching_instruction
import teecclesia.designsystem.generated.resources.matching_left_hint
import teecclesia.designsystem.generated.resources.matching_right_hint

private val COMPACT_BREAKPOINT = 320.dp

@Composable
fun MatchingAnswerInput(
    leftItems: List<TakeExamOption>,
    rightItems: List<TakeExamMatchingRightItem>,
    matchedPairs: Map<Long, String>,
    activeLeftId: Long?,
    onSelectLeft: (Long) -> Unit,
    onSelectRight: (String) -> Unit,
    onClearPair: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val pairColors = listOf(
        Theme.colorScheme.primary,
        Theme.colorScheme.tertiary,
        Theme.colorScheme.secondary
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.matching_instruction),
            style = Theme.typography.bodySmall,
            color = Theme.colorScheme.primary
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= COMPACT_BREAKPOINT) {
                SideBySideMatchingBoard(
                    leftItems = leftItems,
                    rightItems = rightItems,
                    matchedPairs = matchedPairs,
                    activeLeftId = activeLeftId,
                    pairColors = pairColors,
                    onSelectLeft = onSelectLeft,
                    onSelectRight = onSelectRight,
                    onClearPair = onClearPair
                )
            } else {
                StackedMatchingBoard(
                    leftItems = leftItems,
                    rightItems = rightItems,
                    matchedPairs = matchedPairs,
                    activeLeftId = activeLeftId,
                    pairColors = pairColors,
                    onSelectLeft = onSelectLeft,
                    onSelectRight = onSelectRight,
                    onClearPair = onClearPair
                )
            }
        }
    }
}

@Composable
private fun SideBySideMatchingBoard(
    leftItems: List<TakeExamOption>,
    rightItems: List<TakeExamMatchingRightItem>,
    matchedPairs: Map<Long, String>,
    activeLeftId: Long?,
    pairColors: List<Color>,
    onSelectLeft: (Long) -> Unit,
    onSelectRight: (String) -> Unit,
    onClearPair: (Long) -> Unit
) {
    var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val leftCoords = remember { mutableStateMapOf<Long, LayoutCoordinates>() }
    val rightCoords = remember { mutableStateMapOf<String, LayoutCoordinates>() }

    val leftIndexById = leftItems.mapIndexed { index, item -> item.id to index }.toMap()
    val matchedColorByKey = matchedPairs.entries
        .mapNotNull { (leftId, rightKey) ->
            leftIndexById[leftId]?.let { idx -> rightKey to pairColors[idx % pairColors.size] }
        }
        .toMap()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { containerCoords = it }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.matching_left_hint),
                    style = Theme.typography.labelLarge,
                    color = Theme.colorScheme.onSurfaceVariant
                )

                leftItems.forEachIndexed { index, leftItem ->
                    val pairColor = pairColors[index % pairColors.size]
                    val isMatched = matchedPairs[leftItem.id] != null
                    val isActive = activeLeftId == leftItem.id
                    val borderColor = when {
                        isActive -> Theme.colorScheme.primary
                        isMatched -> pairColor
                        else -> Theme.colorScheme.outlineVariant
                    }
                    val bgColor = when {
                        isActive -> Theme.colorScheme.primary.copy(alpha = 0.12f)
                        isMatched -> pairColor.copy(alpha = 0.08f)
                        else -> Theme.colorScheme.background
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { leftCoords[leftItem.id] = it }
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(
                                if (isActive || isMatched) 1.5.dp else 1.dp,
                                borderColor,
                                RoundedCornerShape(10.dp)
                            )
                            .clickableNoRipple { onSelectLeft(leftItem.id) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = leftItem.optionText,
                            style = Theme.typography.bodyMedium,
                            color = Theme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        if (isMatched) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_close),
                                contentDescription = null,
                                tint = Theme.colorScheme.error,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickableNoRipple { onClearPair(leftItem.id) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(36.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.matching_right_hint),
                    style = Theme.typography.labelLarge,
                    color = Theme.colorScheme.onSurfaceVariant
                )

                rightItems.forEach { rightItem ->
                    val pairColor = matchedColorByKey[rightItem.matchKey]
                    val isSelectable = activeLeftId != null
                    val borderColor = when {
                        pairColor != null -> pairColor
                        isSelectable -> Theme.colorScheme.primary.copy(alpha = 0.65f)
                        else -> Theme.colorScheme.outlineVariant
                    }
                    val bgColor = when {
                        pairColor != null -> pairColor.copy(alpha = 0.08f)
                        else -> Theme.colorScheme.background
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { rightCoords[rightItem.matchKey] = it }
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(
                                if (pairColor != null) 1.5.dp else 1.dp,
                                borderColor,
                                RoundedCornerShape(10.dp)
                            )
                            .clickableNoRipple {
                                if (isSelectable) onSelectRight(rightItem.matchKey)
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = rightItem.text,
                            style = Theme.typography.bodyMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        Canvas(modifier = Modifier.matchParentSize()) {
            val root = containerCoords?.takeIf { it.isAttached } ?: return@Canvas
            val strokeWidthPx = 2.5.dp.toPx()
            val dotRadiusPx = 4.dp.toPx()

            matchedPairs.forEach { (leftId, rightKey) ->
                val lCoords = leftCoords[leftId]?.takeIf { it.isAttached } ?: return@forEach
                val rCoords = rightCoords[rightKey]?.takeIf { it.isAttached } ?: return@forEach
                val leftIndex = leftIndexById[leftId] ?: return@forEach
                val pairColor = pairColors[leftIndex % pairColors.size]

                val lPos = root.localPositionOf(lCoords, Offset.Zero)
                val rPos = root.localPositionOf(rCoords, Offset.Zero)
                val lCenterY = lPos.y + lCoords.size.height / 2f
                val rCenterY = rPos.y + rCoords.size.height / 2f

                val (startX, endX) = if (lPos.x < rPos.x) {
                    (lPos.x + lCoords.size.width) to rPos.x
                } else {
                    lPos.x to (rPos.x + rCoords.size.width)
                }

                val midX = (startX + endX) / 2f
                val path = Path().apply {
                    moveTo(startX, lCenterY)
                    cubicTo(midX, lCenterY, midX, rCenterY, endX, rCenterY)
                }
                drawPath(
                    path = path,
                    color = pairColor,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
                drawCircle(color = pairColor, radius = dotRadiusPx, center = Offset(startX, lCenterY))
                drawCircle(color = pairColor, radius = dotRadiusPx, center = Offset(endX, rCenterY))
            }
        }
    }
}

@Composable
private fun StackedMatchingBoard(
    leftItems: List<TakeExamOption>,
    rightItems: List<TakeExamMatchingRightItem>,
    matchedPairs: Map<Long, String>,
    activeLeftId: Long?,
    pairColors: List<Color>,
    onSelectLeft: (Long) -> Unit,
    onSelectRight: (String) -> Unit,
    onClearPair: (Long) -> Unit
) {
    val leftIndexById = leftItems.mapIndexed { index, item -> item.id to (index + 1) }.toMap()
    val matchedLeftIndexByKey = matchedPairs.entries
        .mapNotNull { (leftId, rightKey) ->
            leftIndexById[leftId]?.let { rightKey to it }
        }
        .toMap()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.matching_left_hint),
            style = Theme.typography.labelLarge,
            color = Theme.colorScheme.onSurfaceVariant
        )

        leftItems.forEachIndexed { index, leftItem ->
            val pairNumber = index + 1
            val pairColor = pairColors[index % pairColors.size]
            val isMatched = matchedPairs[leftItem.id] != null
            val isActive = activeLeftId == leftItem.id
            val borderColor = when {
                isActive -> Theme.colorScheme.primary
                isMatched -> pairColor
                else -> Theme.colorScheme.outlineVariant
            }
            val bgColor = when {
                isActive -> Theme.colorScheme.primary.copy(alpha = 0.12f)
                isMatched -> pairColor.copy(alpha = 0.08f)
                else -> Theme.colorScheme.background
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(if (isActive || isMatched) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickableNoRipple { onSelectLeft(leftItem.id) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchNumberBadge(
                    number = pairNumber,
                    color = if (isActive || isMatched) pairColor else Theme.colorScheme.outline
                )
                Text(
                    text = leftItem.optionText,
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                if (isMatched) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = null,
                        tint = Theme.colorScheme.error,
                        modifier = Modifier
                            .size(16.dp)
                            .clickableNoRipple { onClearPair(leftItem.id) }
                    )
                }
            }
        }

        Text(
            text = stringResource(Res.string.matching_right_hint),
            style = Theme.typography.labelLarge,
            color = Theme.colorScheme.onSurfaceVariant
        )

        rightItems.forEach { rightItem ->
            val matchedNumber = matchedLeftIndexByKey[rightItem.matchKey]
            val pairColor = matchedNumber?.let { pairColors[(it - 1) % pairColors.size] }
            val isSelectable = activeLeftId != null
            val borderColor = when {
                pairColor != null -> pairColor
                isSelectable -> Theme.colorScheme.primary.copy(alpha = 0.65f)
                else -> Theme.colorScheme.outlineVariant
            }
            val bgColor = when {
                pairColor != null -> pairColor.copy(alpha = 0.08f)
                else -> Theme.colorScheme.background
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(if (pairColor != null) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickableNoRipple {
                        if (isSelectable) onSelectRight(rightItem.matchKey)
                    }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (matchedNumber != null && pairColor != null) {
                    MatchNumberBadge(
                        number = matchedNumber,
                        color = pairColor
                    )
                }
                Text(
                    text = rightItem.text,
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MatchNumberBadge(
    number: Int,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            style = Theme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Theme.colorScheme.onPrimary
        )
    }
}

@Preview
@Composable
private fun MatchingAnswerInputPreview() {
    Theme {
        MatchingAnswerInput(
            leftItems = listOf(
                TakeExamOption(id = 1L, optionText = "غولغوثا", imageUrl = null),
                TakeExamOption(id = 2L, optionText = "إب أورو", imageUrl = null)
            ),
            rightItems = listOf(
                TakeExamMatchingRightItem(matchKey = "k1", text = "الأيام الفرايحي"),
                TakeExamMatchingRightItem(matchKey = "k2", text = "الجمعة العظيمة")
            ),
            matchedPairs = mapOf(1L to "k2"),
            activeLeftId = 2L,
            onSelectLeft = {},
            onSelectRight = {},
            onClearPair = {}
        )
    }
}
