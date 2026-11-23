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
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.screen.takeExam.StudentQuestionAnswerState
import com.teEcclesia.exams.presentation.shared.components.ExamAudioPlayerCard
import com.teEcclesia.exams.presentation.shared.mapper.formatDuration
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.mic_permission_required
import teecclesia.designsystem.generated.resources.record_audio
import teecclesia.designsystem.generated.resources.stop_recording
import teecclesia.designsystem.generated.resources.uploading_media

@Composable
fun AudioRecordingAnswerInput(
    audioKey: String,
    answerState: StudentQuestionAnswerState,
    maxDurationSeconds: Int?,
    isRecordingThisQuestion: Boolean,
    audioState: ExamAudioState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlay: () -> Unit,
    onRemoveAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (audioState.hasPermissionDenied) {
            Text(
                text = stringResource(Res.string.mic_permission_required),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.error
            )
        }

        when {
            isRecordingThisQuestion -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Theme.colorScheme.error.copy(alpha = 0.08f))
                        .border(1.dp, Theme.colorScheme.error, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val timeLabel = if (maxDurationSeconds != null) {
                        "${audioState.recordingElapsedSeconds.formatDuration()} / ${maxDurationSeconds.formatDuration()}"
                    } else {
                        audioState.recordingElapsedSeconds.formatDuration()
                    }
                    Text(
                        text = timeLabel,
                        style = Theme.typography.titleMedium,
                        color = Theme.colorScheme.error
                    )
                    AppButton(
                        type = AppButtonType.Error,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.stop_recording),
                        onClick = onStopRecording
                    )
                }
            }

            answerState.isUploading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Theme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = Theme.colorScheme.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(Res.string.uploading_media),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.primary
                    )
                }
            }

            answerState.localAudioBytes != null || !answerState.uploadedFileUrl.isNullOrBlank() -> {
                ExamAudioPlayerCard(
                    audioKey = audioKey,
                    durationSeconds = answerState.audioDurationSeconds,
                    audioState = audioState,
                    onTogglePlay = onTogglePlay,
                    onReRecord = onStartRecording,
                    onRemove = onRemoveAudio
                )
            }

            else -> {
                AppButton(
                    type = AppButtonType.Secondary,
                    text = stringResource(Res.string.record_audio),
                    onClick = onStartRecording,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview
@Composable
private fun AudioRecordingAnswerInputPreview() {
    Theme {
        AudioRecordingAnswerInput(
            audioKey = "take_1",
            answerState = StudentQuestionAnswerState(),
            maxDurationSeconds = 120,
            isRecordingThisQuestion = false,
            audioState = ExamAudioState(),
            onStartRecording = {},
            onStopRecording = {},
            onTogglePlay = {},
            onRemoveAudio = {}
        )
    }
}
