package com.teEcclesia.exams.presentation.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.shared.mapper.formatDuration
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.pause_audio
import teecclesia.designsystem.generated.resources.play_audio
import teecclesia.designsystem.generated.resources.re_record
import teecclesia.designsystem.generated.resources.remove_file

@Composable
fun ExamAudioPlayerCard(
    audioKey: String,
    durationSeconds: Int,
    audioState: ExamAudioState,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    onReRecord: (() -> Unit)? = null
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Theme.colorScheme.surfaceVariant)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Theme.colorScheme.primary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                AppButton(
                    type = if (isPlaying) AppButtonType.Secondary else AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(
                        if (isPlaying) Res.string.pause_audio else Res.string.play_audio
                    ),
                    onClick = onTogglePlay
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentPos.formatDuration(),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = effectiveDuration.formatDuration(),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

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

@Preview
@Composable
private fun ExamAudioPlayerCardPreview() {
    Theme {
        ExamAudioPlayerCard(
            audioKey = "q_1",
            durationSeconds = 45,
            audioState = ExamAudioState(
                playingKey = "q_1",
                isPlaying = true,
                playbackPositionSeconds = 18,
                playbackDurationSeconds = 45
            ),
            onTogglePlay = {},
            onRemove = {},
            onReRecord = {}
        )
    }
}
