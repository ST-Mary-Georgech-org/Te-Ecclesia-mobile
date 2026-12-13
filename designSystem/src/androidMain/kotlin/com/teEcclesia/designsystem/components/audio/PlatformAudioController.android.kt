package com.teEcclesia.designsystem.components.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.time.TimeSource

@Composable
actual fun rememberPlatformAudioController(): PlatformAudioController {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val controller = remember(context, scope) {
        AndroidPlatformAudioController(context = context, scope = scope)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        controller.onPermissionResult(granted)
    }

    DisposableEffect(controller, permissionLauncher) {
        controller.bindPermissionRequester {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        onDispose {
            controller.unbindPermissionRequester()
            controller.release()
        }
    }

    return controller
}

private class AndroidPlatformAudioController(
    private val context: Context,
    private val scope: CoroutineScope
) : PlatformAudioController {

    private val _state = MutableStateFlow(AudioControllerState())
    override val state: StateFlow<AudioControllerState> = _state.asStateFlow()

    private var permissionRequester: (() -> Unit)? = null
    private var pendingRecordingRequest: PendingRecordingRequest? = null

    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var recordingTickerJob: Job? = null
    private var activeRecordingCallbacks: PendingRecordingRequest? = null

    private var mediaPlayer: MediaPlayer? = null
    private var playbackTempFile: File? = null
    private var playbackTickerJob: Job? = null

    fun bindPermissionRequester(requester: () -> Unit) {
        permissionRequester = requester
    }

    fun unbindPermissionRequester() {
        permissionRequester = null
    }

    fun onPermissionResult(granted: Boolean) {
        val pending = pendingRecordingRequest
        pendingRecordingRequest = null
        if (granted) {
            _state.update { it.copy(hasPermissionDenied = false) }
            if (pending != null) {
                beginRecording(
                    maxDurationSeconds = pending.maxDurationSeconds,
                    onCompleted = pending.onCompleted,
                    onError = pending.onError
                )
            }
        } else {
            _state.update { it.copy(hasPermissionDenied = true) }
        }
    }

    override fun startRecording(
        maxDurationSeconds: Int?,
        onCompleted: (AudioRecordingResult) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            beginRecording(maxDurationSeconds, onCompleted, onError)
        } else {
            pendingRecordingRequest = PendingRecordingRequest(
                maxDurationSeconds = maxDurationSeconds,
                onCompleted = onCompleted,
                onError = onError
            )
            permissionRequester?.invoke()
        }
    }

    override fun stopRecording() {
        finishRecording(deliverResult = true)
    }

    override fun cancelRecording() {
        finishRecording(deliverResult = false)
    }

    override fun togglePlayBytes(
        key: String,
        bytes: ByteArray,
        onError: (Throwable) -> Unit
    ) {
        if (handleExistingPlaybackToggle(key)) return

        stopPlayback()
        _state.update {
            it.copy(
                playingKey = key,
                isPlaying = false,
                isPlaybackLoading = true,
                playbackPositionSeconds = 0,
                playbackDurationSeconds = 0
            )
        }

        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    File.createTempFile("audio_play_", AUDIO_EXTENSION, context.cacheDir).apply {
                        writeBytes(bytes)
                    }
                }
                if (_state.value.playingKey != key) {
                    file.delete()
                    return@launch
                }
                playbackTempFile = file
                prepareAndPlay(key = key, dataSource = file.absolutePath, onError = onError)
            } catch (expected: CancellationException) {
                throw expected
            } catch (expected: Exception) {
                stopPlayback()
                onError(expected)
            }
        }
    }

    override fun togglePlayFile(
        key: String,
        filePath: String,
        onError: (Throwable) -> Unit
    ) {
        if (handleExistingPlaybackToggle(key)) return

        stopPlayback()
        _state.update {
            it.copy(
                playingKey = key,
                isPlaying = false,
                isPlaybackLoading = true,
                playbackPositionSeconds = 0,
                playbackDurationSeconds = 0
            )
        }
        prepareAndPlay(key = key, dataSource = filePath, onError = onError)
    }

    override fun togglePlayUrl(
        key: String,
        url: String,
        onError: (Throwable) -> Unit
    ) {
        if (handleExistingPlaybackToggle(key)) return

        stopPlayback()
        _state.update {
            it.copy(
                playingKey = key,
                isPlaying = false,
                isPlaybackLoading = true,
                playbackPositionSeconds = 0,
                playbackDurationSeconds = 0
            )
        }
        prepareAndPlay(key = key, dataSource = url, onError = onError)
    }

    override fun seekTo(positionSeconds: Int) {
        val player = mediaPlayer ?: return
        val durationSec = _state.value.playbackDurationSeconds
        val clamped = if (durationSec > 0) positionSeconds.coerceIn(0, durationSec) else positionSeconds.coerceAtLeast(0)
        try {
            player.seekTo(clamped * MILLIS_PER_SECOND)
            _state.update { it.copy(playbackPositionSeconds = clamped) }
        } catch (_: Exception) {
        }
    }

    override fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val player = mediaPlayer ?: return
        try {
            val wasPlaying = player.isPlaying
            player.playbackParams = player.playbackParams.setSpeed(clamped)
            if (!wasPlaying && player.isPlaying) {
                player.pause()
            }
        } catch (_: Exception) {
        }
    }

    override fun stopPlayback() {
        playbackTickerJob?.cancel()
        playbackTickerJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        playbackTempFile?.delete()
        playbackTempFile = null
        _state.update {
            it.copy(
                playingKey = null,
                isPlaying = false,
                isPlaybackLoading = false,
                playbackPositionSeconds = 0,
                playbackDurationSeconds = 0
            )
        }
    }

    override fun clearPermissionDenied() {
        _state.update { it.copy(hasPermissionDenied = false) }
    }

    override fun release() {
        cancelRecording()
        stopPlayback()
    }

    private fun beginRecording(
        maxDurationSeconds: Int?,
        onCompleted: (AudioRecordingResult) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        stopPlayback()
        cancelRecording()

        try {
            val file = File.createTempFile("audio_record_", AUDIO_EXTENSION, context.cacheDir)
            val recorder = createMediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(AUDIO_BIT_RATE)
                setAudioSamplingRate(AUDIO_SAMPLE_RATE)
                setAudioChannels(AUDIO_CHANNELS)
                if (maxDurationSeconds != null && maxDurationSeconds > 0) {
                    setMaxDuration((maxDurationSeconds + 1) * MILLIS_PER_SECOND)
                }
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            recordingFile = file
            activeRecordingCallbacks = PendingRecordingRequest(
                maxDurationSeconds = maxDurationSeconds,
                onCompleted = onCompleted,
                onError = onError
            )
            _state.update {
                it.copy(
                    isRecording = true,
                    recordingElapsedSeconds = 0,
                    maxRecordingSeconds = maxDurationSeconds,
                    hasPermissionDenied = false
                )
            }
            startRecordingTicker(maxDurationSeconds)
        } catch (expected: Exception) {
            recordingFile?.delete()
            recordingFile = null
            mediaRecorder = null
            activeRecordingCallbacks = null
            onError(expected)
        }
    }

    private fun startRecordingTicker(maxDurationSeconds: Int?) {
        recordingTickerJob?.cancel()
        val mark = TimeSource.Monotonic.markNow()
        recordingTickerJob = scope.launch {
            while (isActive && _state.value.isRecording) {
                val elapsed = mark.elapsedNow().inWholeSeconds.toInt()
                _state.update { it.copy(recordingElapsedSeconds = elapsed) }
                if (maxDurationSeconds != null && elapsed >= maxDurationSeconds) {
                    stopRecording()
                    break
                }
                delay(TICKER_INTERVAL_MS)
            }
        }
    }

    private fun finishRecording(deliverResult: Boolean) {
        recordingTickerJob?.cancel()
        recordingTickerJob = null

        val recorder = mediaRecorder
        val file = recordingFile
        val callbacks = activeRecordingCallbacks
        val elapsedSeconds = _state.value.recordingElapsedSeconds

        mediaRecorder = null
        recordingFile = null
        activeRecordingCallbacks = null
        _state.update {
            it.copy(
                isRecording = false,
                recordingElapsedSeconds = 0,
                maxRecordingSeconds = null
            )
        }

        if (recorder == null) {
            file?.delete()
            return
        }

        var stopException: Exception? = null
        try {
            recorder.stop()
        } catch (expected: Exception) {
            stopException = expected
        } finally {
            try {
                recorder.release()
            } catch (_: Exception) {
            }
        }

        if (!deliverResult || callbacks == null || file == null) {
            file?.delete()
            return
        }

        scope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    try {
                        if (file.exists()) file.readBytes() else ByteArray(0)
                    } finally {
                        file.delete()
                    }
                }
                if (bytes.isNotEmpty()) {
                    callbacks.onCompleted(
                        AudioRecordingResult(
                            bytes = bytes,
                            fileName = "${file.nameWithoutExtension}$AUDIO_EXTENSION",
                            mimeType = MIME_AUDIO_MP4,
                            durationSeconds = elapsedSeconds.coerceAtLeast(1)
                        )
                    )
                } else {
                    callbacks.onError(stopException ?: IllegalStateException("Empty recording"))
                }
            } catch (expected: CancellationException) {
                throw expected
            } catch (expected: Exception) {
                callbacks.onError(expected)
            }
        }
    }

    private fun handleExistingPlaybackToggle(key: String): Boolean {
        val currentState = _state.value
        val existingPlayer = mediaPlayer
        if (currentState.playingKey != key || existingPlayer == null || currentState.isPlaybackLoading) {
            return false
        }
        return try {
            if (existingPlayer.isPlaying) {
                existingPlayer.pause()
                playbackTickerJob?.cancel()
                playbackTickerJob = null
                _state.update { it.copy(isPlaying = false) }
            } else {
                existingPlayer.start()
                applySpeedSafely(existingPlayer, _state.value.playbackSpeed)
                _state.update { it.copy(isPlaying = true) }
                startPlaybackTicker()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun prepareAndPlay(
        key: String,
        dataSource: String,
        onError: (Throwable) -> Unit
    ) {
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(dataSource)
                setOnPreparedListener { mp ->
                    if (_state.value.playingKey != key) {
                        mp.release()
                        return@setOnPreparedListener
                    }
                    val durationSec = (mp.duration / MILLIS_PER_SECOND).coerceAtLeast(0)
                    mp.start()
                    applySpeedSafely(mp, _state.value.playbackSpeed)
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isPlaybackLoading = false,
                            playbackPositionSeconds = 0,
                            playbackDurationSeconds = durationSec
                        )
                    }
                    startPlaybackTicker()
                }
                setOnCompletionListener {
                    stopPlayback()
                }
                setOnErrorListener { _, what, extra ->
                    stopPlayback()
                    onError(IllegalStateException("Audio playback error ($what, $extra)"))
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (expected: Exception) {
            stopPlayback()
            onError(expected)
        }
    }

    private fun startPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                val positionSec = try {
                    mediaPlayer?.currentPosition?.div(MILLIS_PER_SECOND)?.coerceAtLeast(0) ?: 0
                } catch (_: Exception) {
                    0
                }
                _state.update { it.copy(playbackPositionSeconds = positionSec) }
                delay(TICKER_INTERVAL_MS)
            }
        }
    }

    private fun applySpeedSafely(player: MediaPlayer, speed: Float) {
        if (speed == 1f) return
        try {
            player.playbackParams = player.playbackParams.setSpeed(speed)
        } catch (_: Exception) {
        }
    }

    private fun createMediaRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
    }

    private data class PendingRecordingRequest(
        val maxDurationSeconds: Int?,
        val onCompleted: (AudioRecordingResult) -> Unit,
        val onError: (Throwable) -> Unit
    )

    private companion object {
        const val AUDIO_BIT_RATE = 64_000
        const val AUDIO_SAMPLE_RATE = 44_100
        const val AUDIO_CHANNELS = 1
        const val MILLIS_PER_SECOND = 1000
        const val TICKER_INTERVAL_MS = 250L
        const val AUDIO_EXTENSION = ".m4a"
        const val MIME_AUDIO_MP4 = "audio/mp4"
    }
}
