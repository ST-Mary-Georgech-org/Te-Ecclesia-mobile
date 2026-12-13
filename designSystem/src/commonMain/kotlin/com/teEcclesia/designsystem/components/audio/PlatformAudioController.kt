package com.teEcclesia.designsystem.components.audio

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

interface PlatformAudioController {
    val state: StateFlow<AudioControllerState>

    fun startRecording(
        maxDurationSeconds: Int? = null,
        onCompleted: (AudioRecordingResult) -> Unit,
        onError: (Throwable) -> Unit
    )

    fun stopRecording()

    fun cancelRecording()

    fun togglePlayBytes(
        key: String,
        bytes: ByteArray,
        onError: (Throwable) -> Unit
    )

    fun togglePlayFile(
        key: String,
        filePath: String,
        onError: (Throwable) -> Unit
    )

    fun togglePlayUrl(
        key: String,
        url: String,
        onError: (Throwable) -> Unit
    )

    fun seekTo(positionSeconds: Int)

    fun setPlaybackSpeed(speed: Float)

    fun stopPlayback()

    fun clearPermissionDenied()

    fun release()
}

@Composable
expect fun rememberPlatformAudioController(): PlatformAudioController
