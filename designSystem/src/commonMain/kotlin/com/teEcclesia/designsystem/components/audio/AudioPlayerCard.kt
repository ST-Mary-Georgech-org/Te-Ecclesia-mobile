package com.teEcclesia.designsystem.components.audio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.formatTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_audio_wave
import teecclesia.designsystem.generated.resources.ic_forward_10
import teecclesia.designsystem.generated.resources.ic_pause
import teecclesia.designsystem.generated.resources.ic_play
import teecclesia.designsystem.generated.resources.ic_replay_10
import teecclesia.designsystem.generated.resources.pause_audio
import teecclesia.designsystem.generated.resources.play_audio
import teecclesia.designsystem.generated.resources.playback_speed_label
import teecclesia.designsystem.generated.resources.re_record
import teecclesia.designsystem.generated.resources.remove_file
import teecclesia.designsystem.generated.resources.seek_backward_10s
import teecclesia.designsystem.generated.resources.seek_forward_10s
import kotlin.math.roundToInt

@Composable
fun AudioPlayerCard(
    audioKey: String,
    durationSeconds: Int,
    audioState: AudioControllerState,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    onRemove: (() -> Unit)? = null,
    onReRecord: (() -> Unit)? = null,
    onSeek: ((Int) -> Unit)? = null,
    onCycleSpeed: (() -> Unit)? = null
) {
    val isCurrent = audioState.playingKey == audioKey
    val isPlaying = isCurrent && audioState.isPlaying
    val isLoading = isCurrent && audioState.isPlaybackLoading
    val effectiveDuration = if (isCurrent && audioState.playbackDurationSeconds > 0) {
        audioState.playbackDurationSeconds
    } else {
        durationSeconds
    }
    val currentPos = if (isCurrent) audioState.playbackPositionSeconds else 0
    val progress = if (effectiveDuration > 0) {
        (currentPos.toFloat() / effectiveDuration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    var dragFraction by remember(audioKey) { mutableStateOf<Float?>(null) }
    val displayPos = dragFraction?.let { (it * effectiveDuration).roundToInt() } ?: currentPos
    val canSeek = onSeek != null && isCurrent && effectiveDuration > 0
    val speedText = if (audioState.playbackSpeed % 1f == 0f) {
        audioState.playbackSpeed.toInt().toString()
    } else {
        audioState.playbackSpeed.toString()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Theme.colorScheme.surfaceVariant)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!title.isNullOrBlank()) {
            AudioHeaderRow(
                title = title,
                speedText = speedText,
                onCycleSpeed = onCycleSpeed
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AudioSeekBar(
                    progress = dragFraction ?: progress,
                    isDragging = dragFraction != null,
                    seekable = canSeek,
                    onFractionChange = { dragFraction = it },
                    onSeekCommit = { fraction ->
                        dragFraction = null
                        val target = (fraction * effectiveDuration).roundToInt()
                        onSeek?.invoke(target)
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(displayPos),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTime(effectiveDuration),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        AudioTransportRow(
            isPlaying = isPlaying,
            isLoading = isLoading,
            showSeekButtons = onSeek != null,
            seekEnabled = canSeek,
            speedText = if (title.isNullOrBlank() && onCycleSpeed != null) speedText else null,
            onTogglePlay = onTogglePlay,
            onSeekBackward = {
                onSeek?.invoke((currentPos - SEEK_STEP_SECONDS).coerceAtLeast(0))
            },
            onSeekForward = {
                val maxPos = if (effectiveDuration > 0) effectiveDuration else currentPos + SEEK_STEP_SECONDS
                onSeek?.invoke((currentPos + SEEK_STEP_SECONDS).coerceAtMost(maxPos))
            },
            onCycleSpeed = onCycleSpeed
        )

        if (onReRecord != null || onRemove != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onReRecord != null) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.re_record),
                        onClick = onReRecord,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (onRemove != null) {
                    AppButton(
                        type = AppButtonType.Error,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.remove_file),
                        onClick = onRemove,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioHeaderRow(
    title: String,
    speedText: String,
    onCycleSpeed: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Theme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_audio_wave),
                contentDescription = null,
                tint = Theme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = title,
            style = Theme.typography.labelLarge,
            color = Theme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (onCycleSpeed != null) {
            SpeedBadge(
                speedText = speedText,
                onClick = onCycleSpeed
            )
        }
    }
}

@Composable
private fun AudioSeekBar(
    progress: Float,
    isDragging: Boolean,
    seekable: Boolean,
    onFractionChange: (Float) -> Unit,
    onSeekCommit: (Float) -> Unit
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val trackColor = Theme.colorScheme.onSurface.copy(alpha = 0.16f)
    val activeColor = Theme.colorScheme.primary
    val haloColor = Theme.colorScheme.primary.copy(alpha = 0.22f)
    val latestOnFractionChange by rememberUpdatedState(onFractionChange)
    val latestOnSeekCommit by rememberUpdatedState(onSeekCommit)
    var widthPx by remember { mutableFloatStateOf(0f) }
    var latestDragFraction by remember { mutableFloatStateOf(clampedProgress) }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .pointerInput(seekable) {
                if (!seekable) return@pointerInput
                detectTapGestures { offset ->
                    if (widthPx > 0f) {
                        val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                        latestOnSeekCommit(fraction)
                    }
                }
            }
            .pointerInput(seekable) {
                if (!seekable) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (widthPx > 0f) {
                            latestDragFraction = (offset.x / widthPx).coerceIn(0f, 1f)
                            latestOnFractionChange(latestDragFraction)
                        }
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        if (widthPx > 0f) {
                            latestDragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                            latestOnFractionChange(latestDragFraction)
                        }
                    },
                    onDragEnd = {
                        latestOnSeekCommit(latestDragFraction)
                    },
                    onDragCancel = {
                        latestOnSeekCommit(latestDragFraction)
                    }
                )
            }
    ) {
        val trackHeightPx = 4.dp.toPx()
        val thumbRadiusPx = if (isDragging) 7.5.dp.toPx() else 6.dp.toPx()
        val horizontalInset = thumbRadiusPx
        val usableWidth = (size.width - horizontalInset * 2f).coerceAtLeast(0f)
        val centerY = size.height / 2f
        val startX = horizontalInset
        val endX = size.width - horizontalInset
        val thumbX = startX + usableWidth * clampedProgress

        drawLine(
            color = trackColor,
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = trackHeightPx,
            cap = StrokeCap.Round
        )
        if (clampedProgress > 0f) {
            drawLine(
                color = activeColor,
                start = Offset(startX, centerY),
                end = Offset(thumbX, centerY),
                strokeWidth = trackHeightPx,
                cap = StrokeCap.Round
            )
        }
        if (seekable || clampedProgress > 0f) {
            if (isDragging) {
                drawCircle(
                    color = haloColor,
                    radius = 12.dp.toPx(),
                    center = Offset(thumbX, centerY)
                )
            }
            drawCircle(
                color = activeColor,
                radius = thumbRadiusPx,
                center = Offset(thumbX, centerY)
            )
        }
    }
}

@Composable
private fun AudioTransportRow(
    isPlaying: Boolean,
    isLoading: Boolean,
    showSeekButtons: Boolean,
    seekEnabled: Boolean,
    speedText: String?,
    onTogglePlay: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeekForward: () -> Unit,
    onCycleSpeed: (() -> Unit)?
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (showSeekButtons) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .alpha(if (seekEnabled) 1f else 0.35f)
                            .clickable(enabled = seekEnabled, onClick = onSeekBackward),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_replay_10),
                            contentDescription = stringResource(Res.string.seek_backward_10s),
                            tint = Theme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Theme.colorScheme.primary)
                        .clickable(enabled = !isLoading, onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Theme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                            contentDescription = stringResource(
                                if (isPlaying) Res.string.pause_audio else Res.string.play_audio
                            ),
                            tint = Theme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (showSeekButtons) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .alpha(if (seekEnabled) 1f else 0.35f)
                            .clickable(enabled = seekEnabled, onClick = onSeekForward),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_forward_10),
                            contentDescription = stringResource(Res.string.seek_forward_10s),
                            tint = Theme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (speedText != null && onCycleSpeed != null) {
                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    SpeedBadge(speedText = speedText, onClick = onCycleSpeed)
                }
            }
        }
    }
}

@Composable
private fun SpeedBadge(
    speedText: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(Res.string.playback_speed_label, speedText),
            style = Theme.typography.labelSmall,
            color = Theme.colorScheme.primary
        )
    }
}

@Preview
@Composable
private fun AudioPlayerCardPreview() {
    Theme {
        AudioPlayerCard(
            audioKey = "audio_1",
            durationSeconds = 65,
            audioState = AudioControllerState(
                playingKey = "audio_1",
                isPlaying = true,
                playbackPositionSeconds = 22,
                playbackDurationSeconds = 65
            ),
            onTogglePlay = {},
            title = "SB Music_ Grass Skirt Chase(MP3_320K)",
            onSeek = {},
            onCycleSpeed = {}
        )
    }
}

private const val SEEK_STEP_SECONDS = 10
