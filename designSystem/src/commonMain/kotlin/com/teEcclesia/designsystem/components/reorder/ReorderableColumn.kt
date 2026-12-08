package com.teEcclesia.designsystem.components.reorder

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.withTimeoutOrNull

private const val DEFAULT_HOLD_DURATION_MS = 160L
private const val DRAG_SCALE = 1.02f
private val DRAG_ELEVATION = 8.dp

@Composable
fun <T> ReorderableColumn(
    items: List<T>,
    itemKey: (T) -> Any,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    verticalSpacing: Dp = 8.dp,
    holdDurationMillis: Long = DEFAULT_HOLD_DURATION_MS,
    itemContent: @Composable (index: Int, item: T, isDragging: Boolean) -> Unit
) {
    val density = LocalDensity.current
    val spacingPx = with(density) { verticalSpacing.toPx() }
    val dragElevationPx = with(density) { DRAG_ELEVATION.toPx() }
    val haptic = LocalHapticFeedback.current

    val currentItems by rememberUpdatedState(items)
    val currentItemKey by rememberUpdatedState(itemKey)
    val currentOnMove by rememberUpdatedState(onMove)

    val itemHeights = remember { mutableStateMapOf<Any, Int>() }
    var draggingKey by remember { mutableStateOf<Any?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        items.forEachIndexed { index, item ->
            val key = itemKey(item)
            key(key) {
                val isDragging = draggingKey == key
                val latestIndex by rememberUpdatedState(index)
                val scale by animateFloatAsState(targetValue = if (isDragging) DRAG_SCALE else 1f)
                val elevation by animateFloatAsState(
                    targetValue = if (isDragging) dragElevationPx else 0f
                )

                Box(
                    modifier = Modifier
                        .zIndex(if (isDragging) 1f else 0f)
                        .onSizeChanged { itemHeights[key] = it.height }
                        .graphicsLayer {
                            translationY = if (isDragging) dragOffsetY else 0f
                            scaleX = scale
                            scaleY = scale
                            shadowElevation = elevation
                        }
                        .pointerInput(key, holdDurationMillis) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var abortedBeforeHold = false

                                val holdExpired = withTimeoutOrNull(holdDurationMillis) {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                        if (change == null || !change.pressed) {
                                            abortedBeforeHold = true
                                            return@withTimeoutOrNull Unit
                                        }
                                        val distance = (change.position - down.position).getDistance()
                                        if (distance > viewConfiguration.touchSlop) {
                                            abortedBeforeHold = true
                                            return@withTimeoutOrNull Unit
                                        }
                                    }
                                }

                                if (holdExpired != null || abortedBeforeHold) {
                                    return@awaitEachGesture
                                }

                                draggingKey = key
                                dragOffsetY = 0f
                                var activeIndex = latestIndex
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                        if (change == null || !change.pressed) break

                                        val dy = change.positionChange().y
                                        change.consume()
                                        dragOffsetY += dy

                                        val list = currentItems
                                        if (dragOffsetY > 0f && activeIndex < list.lastIndex) {
                                            val nextKey = currentItemKey(list[activeIndex + 1])
                                            val nextHeight =
                                                (itemHeights[nextKey] ?: 0).toFloat() + spacingPx
                                            if (nextHeight > 0f && dragOffsetY > nextHeight / 2f) {
                                                currentOnMove(activeIndex, activeIndex + 1)
                                                dragOffsetY -= nextHeight
                                                activeIndex += 1
                                            }
                                        } else if (dragOffsetY < 0f && activeIndex > 0) {
                                            val prevKey = currentItemKey(list[activeIndex - 1])
                                            val prevHeight =
                                                (itemHeights[prevKey] ?: 0).toFloat() + spacingPx
                                            if (prevHeight > 0f && dragOffsetY < -prevHeight / 2f) {
                                                currentOnMove(activeIndex, activeIndex - 1)
                                                dragOffsetY += prevHeight
                                                activeIndex -= 1
                                            }
                                        }
                                    }
                                } finally {
                                    draggingKey = null
                                    dragOffsetY = 0f
                                }
                            }
                        }
                ) {
                    itemContent(index, item, isDragging)
                }
            }
        }
    }
}
