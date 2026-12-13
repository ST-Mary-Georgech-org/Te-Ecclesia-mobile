package com.teEcclesia.designsystem.components.audio

data class AudioControllerState(
    val isRecording: Boolean = false,
    val recordingElapsedSeconds: Int = 0,
    val maxRecordingSeconds: Int? = null,
    val hasPermissionDenied: Boolean = false,
    val playingKey: String? = null,
    val isPlaying: Boolean = false,
    val isPlaybackLoading: Boolean = false,
    val playbackPositionSeconds: Int = 0,
    val playbackDurationSeconds: Int = 0,
    val playbackSpeed: Float = 1f
)
