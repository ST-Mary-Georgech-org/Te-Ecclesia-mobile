package com.teEcclesia.exams.presentation.audio

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

interface ExamAudioController {
    val state: StateFlow<ExamAudioState>

    fun startRecording(
        maxDurationSeconds: Int?,
        onCompleted: (AudioRecordingData) -> Unit,
        onError: (Throwable) -> Unit
    )

    fun stopRecording()

    fun cancelRecording()

    fun togglePlayBytes(
        key: String,
        bytes: ByteArray,
        onError: (Throwable) -> Unit
    )

    fun togglePlayUrl(
        key: String,
        url: String,
        onError: (Throwable) -> Unit
    )

    fun stopPlayback()

    fun clearPermissionDenied()

    fun release()
}

@Composable
expect fun rememberExamAudioController(): ExamAudioController
