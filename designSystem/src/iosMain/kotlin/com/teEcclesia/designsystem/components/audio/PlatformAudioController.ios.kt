package com.teEcclesia.designsystem.components.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.refTo
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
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
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioQualityMedium
import platform.AVFAudio.AVAudioRecorder
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDefaultToSpeaker
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionModeDefault
import platform.AVFAudio.AVAudioSessionRecordPermissionGranted
import platform.AVFAudio.AVEncoderAudioQualityKey
import platform.AVFAudio.AVEncoderBitRateKey
import platform.AVFAudio.AVFormatIDKey
import platform.AVFAudio.AVNumberOfChannelsKey
import platform.AVFAudio.AVSampleRateKey
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.seekToTime
import platform.CoreAudioTypes.kAudioFormatMPEG4AAC
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.dataWithBytes
import platform.Foundation.dataWithContentsOfURL
import platform.darwin.NSObjectProtocol
import platform.posix.memcpy
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

@Composable
actual fun rememberPlatformAudioController(): PlatformAudioController {
    val scope = rememberCoroutineScope()
    val controller = remember(scope) {
        IosPlatformAudioController(scope = scope)
    }

    DisposableEffect(controller) {
        onDispose {
            controller.release()
        }
    }

    return controller
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class IosPlatformAudioController(
    private val scope: CoroutineScope
) : PlatformAudioController {

    private val _state = MutableStateFlow(AudioControllerState())
    override val state: StateFlow<AudioControllerState> = _state.asStateFlow()

    private var audioRecorder: AVAudioRecorder? = null
    private var recordingUrl: NSURL? = null
    private var recordingTickerJob: Job? = null
    private var activeRecordingCallbacks: PendingRecordingRequest? = null

    private var localPlayer: AVAudioPlayer? = null
    private var remotePlayer: AVPlayer? = null
    private var remoteEndObserver: NSObjectProtocol? = null
    private var isPausedByUser: Boolean = false
    private var playbackTickerJob: Job? = null

    override fun startRecording(
        maxDurationSeconds: Int?,
        onCompleted: (AudioRecordingResult) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val session = AVAudioSession.sharedInstance()
        if (session.recordPermission == AVAudioSessionRecordPermissionGranted) {
            beginRecording(maxDurationSeconds, onCompleted, onError)
        } else {
            session.requestRecordPermission { granted ->
                scope.launch(Dispatchers.Main) {
                    if (granted) {
                        _state.update { it.copy(hasPermissionDenied = false) }
                        beginRecording(maxDurationSeconds, onCompleted, onError)
                    } else {
                        _state.update { it.copy(hasPermissionDenied = true) }
                    }
                }
            }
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

        try {
            configurePlaybackSession()
            val nsData = bytes.toNSData() ?: error("Empty audio buffer")
            val player = memScoped {
                val err = alloc<ObjCObjectVar<NSError?>>()
                val created = AVAudioPlayer(data = nsData, error = err.ptr)
                if (err.value != null) {
                    error(err.value?.localizedDescription ?: "Failed to decode audio")
                }
                created
            }
            startLocalPlayer(player)
        } catch (expected: Exception) {
            stopPlayback()
            onError(expected)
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

        try {
            configurePlaybackSession()
            val fileUrl = NSURL.fileURLWithPath(filePath)
            val player = memScoped {
                val err = alloc<ObjCObjectVar<NSError?>>()
                val created = AVAudioPlayer(contentsOfURL = fileUrl, error = err.ptr)
                if (err.value != null) {
                    error(err.value?.localizedDescription ?: "Failed to open audio file")
                }
                created
            }
            startLocalPlayer(player)
        } catch (expected: Exception) {
            stopPlayback()
            onError(expected)
        }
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

        try {
            configurePlaybackSession()
            val nsUrl = NSURL.URLWithString(url) ?: error("Invalid audio URL")
            val player = AVPlayer.playerWithURL(nsUrl)
            remotePlayer = player
            isPausedByUser = false

            remoteEndObserver = NSNotificationCenter.defaultCenter.addObserverForName(
                name = AVPlayerItemDidPlayToEndTimeNotification,
                `object` = player.currentItem,
                queue = NSOperationQueue.mainQueue
            ) { _ ->
                stopPlayback()
            }

            player.play()
            if (_state.value.playbackSpeed != 1f) {
                player.rate = _state.value.playbackSpeed
            }
            startRemotePlaybackTicker(onError)
        } catch (expected: Exception) {
            stopPlayback()
            onError(expected)
        }
    }

    override fun seekTo(positionSeconds: Int) {
        val durationSec = _state.value.playbackDurationSeconds
        val clamped = if (durationSec > 0) positionSeconds.coerceIn(0, durationSec) else positionSeconds.coerceAtLeast(0)
        localPlayer?.let { player ->
            player.currentTime = clamped.toDouble()
            _state.update { it.copy(playbackPositionSeconds = clamped) }
            return
        }
        remotePlayer?.let { player ->
            player.seekToTime(CMTimeMakeWithSeconds(clamped.toDouble(), preferredTimescale = 600))
            _state.update { it.copy(playbackPositionSeconds = clamped) }
        }
    }

    override fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        _state.update { it.copy(playbackSpeed = clamped) }
        localPlayer?.let { player ->
            player.enableRate = true
            player.rate = clamped
        }
        remotePlayer?.let { player ->
            if (!isPausedByUser) {
                player.rate = clamped
            }
        }
    }

    override fun stopPlayback() {
        playbackTickerJob?.cancel()
        playbackTickerJob = null
        remoteEndObserver?.let {
            NSNotificationCenter.defaultCenter.removeObserver(it)
        }
        remoteEndObserver = null
        localPlayer?.stop()
        localPlayer = null
        remotePlayer?.pause()
        remotePlayer = null
        isPausedByUser = false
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

    private fun startLocalPlayer(player: AVAudioPlayer) {
        localPlayer = player
        isPausedByUser = false
        player.prepareToPlay()
        player.play()
        val durationSec = player.duration.toInt().coerceAtLeast(0)
        _state.update {
            it.copy(
                isPlaying = true,
                isPlaybackLoading = false,
                playbackPositionSeconds = 0,
                playbackDurationSeconds = durationSec
            )
        }
        startLocalPlaybackTicker()
    }

    private fun beginRecording(
        maxDurationSeconds: Int?,
        onCompleted: (AudioRecordingResult) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        stopPlayback()
        cancelRecording()

        try {
            configureRecordingSession()
            val fileName = "audio_record_${NSUUID().UUIDString}$AUDIO_EXTENSION"
            val tempPath = "${NSTemporaryDirectory()}$fileName"
            val fileUrl = NSURL.fileURLWithPath(tempPath)
            val settings: Map<Any?, Any?> = mapOf(
                AVFormatIDKey to kAudioFormatMPEG4AAC.toInt(),
                AVSampleRateKey to AUDIO_SAMPLE_RATE,
                AVNumberOfChannelsKey to AUDIO_CHANNELS,
                AVEncoderBitRateKey to AUDIO_BIT_RATE,
                AVEncoderAudioQualityKey to AVAudioQualityMedium
            )

            val recorder = memScoped {
                val err = alloc<ObjCObjectVar<NSError?>>()
                val created = AVAudioRecorder(uRL = fileUrl, settings = settings, error = err.ptr)
                if (err.value != null) {
                    error(err.value?.localizedDescription ?: "Failed to initialize recorder")
                }
                created
            }

            if (!recorder.prepareToRecord() || !recorder.record()) {
                error("Failed to start audio recording")
            }

            audioRecorder = recorder
            recordingUrl = fileUrl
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
            recordingUrl?.let { NSFileManager.defaultManager.removeItemAtURL(it, null) }
            recordingUrl = null
            audioRecorder = null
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
                delay(TICKER_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun finishRecording(deliverResult: Boolean) {
        recordingTickerJob?.cancel()
        recordingTickerJob = null

        val recorder = audioRecorder
        val fileUrl = recordingUrl
        val callbacks = activeRecordingCallbacks
        val elapsedSeconds = _state.value.recordingElapsedSeconds

        audioRecorder = null
        recordingUrl = null
        activeRecordingCallbacks = null
        _state.update {
            it.copy(
                isRecording = false,
                recordingElapsedSeconds = 0,
                maxRecordingSeconds = null
            )
        }

        recorder?.stop()

        if (!deliverResult || callbacks == null || fileUrl == null) {
            fileUrl?.let { NSFileManager.defaultManager.removeItemAtURL(it, null) }
            return
        }

        scope.launch {
            try {
                val bytes = withContext(Dispatchers.Default) {
                    try {
                        NSData.dataWithContentsOfURL(fileUrl)?.toByteArray() ?: ByteArray(0)
                    } finally {
                        NSFileManager.defaultManager.removeItemAtURL(fileUrl, null)
                    }
                }
                if (bytes.isNotEmpty()) {
                    val fileName = fileUrl.lastPathComponent ?: "recording$AUDIO_EXTENSION"
                    callbacks.onCompleted(
                        AudioRecordingResult(
                            bytes = bytes,
                            fileName = fileName,
                            mimeType = MIME_AUDIO_MP4,
                            durationSeconds = elapsedSeconds.coerceAtLeast(1)
                        )
                    )
                } else {
                    callbacks.onError(IllegalStateException("Empty recording"))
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
        if (currentState.playingKey != key || currentState.isPlaybackLoading) {
            return false
        }
        val local = localPlayer
        if (local != null) {
            if (currentState.isPlaying) {
                isPausedByUser = true
                local.pause()
                playbackTickerJob?.cancel()
                playbackTickerJob = null
                _state.update { it.copy(isPlaying = false) }
            } else {
                isPausedByUser = false
                local.enableRate = true
                local.rate = _state.value.playbackSpeed
                local.play()
                _state.update { it.copy(isPlaying = true) }
                startLocalPlaybackTicker()
            }
            return true
        }
        val remote = remotePlayer
        if (remote != null) {
            if (currentState.isPlaying) {
                isPausedByUser = true
                remote.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                isPausedByUser = false
                remote.play()
                if (_state.value.playbackSpeed != 1f) {
                    remote.rate = _state.value.playbackSpeed
                }
                _state.update { it.copy(isPlaying = true) }
            }
            return true
        }
        return false
    }

    private fun startLocalPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = scope.launch {
            while (isActive && localPlayer != null) {
                val player = localPlayer ?: break
                val positionSec = player.currentTime.toInt().coerceAtLeast(0)
                if (!player.playing && !isPausedByUser) {
                    stopPlayback()
                    break
                }
                _state.update { it.copy(playbackPositionSeconds = positionSec) }
                delay(TICKER_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun startRemotePlaybackTicker(onError: (Throwable) -> Unit) {
        playbackTickerJob?.cancel()
        playbackTickerJob = scope.launch {
            while (isActive && remotePlayer != null) {
                val player = remotePlayer ?: break
                val item = player.currentItem
                if (item?.status == AVPlayerItemStatusFailed) {
                    val errorMsg = item.error?.localizedDescription ?: "Audio playback failed"
                    stopPlayback()
                    onError(IllegalStateException(errorMsg))
                    break
                }
                val rawDuration = item?.duration?.let { CMTimeGetSeconds(it) } ?: Double.NaN
                val durationReady = !rawDuration.isNaN() && !rawDuration.isInfinite() && rawDuration > 0.0
                val positionSec = CMTimeGetSeconds(player.currentTime())
                    .takeIf { !it.isNaN() && !it.isInfinite() && it >= 0.0 }
                    ?.toInt() ?: 0
                _state.update {
                    it.copy(
                        isPlaybackLoading = !durationReady,
                        isPlaying = !isPausedByUser && durationReady,
                        playbackPositionSeconds = positionSec,
                        playbackDurationSeconds = if (durationReady) rawDuration.toInt() else 0
                    )
                }
                delay(TICKER_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun configureRecordingSession() {
        val session = AVAudioSession.sharedInstance()
        memScoped {
            val error = alloc<ObjCObjectVar<NSError?>>()
            session.setCategory(
                category = AVAudioSessionCategoryPlayAndRecord,
                mode = AVAudioSessionModeDefault,
                options = AVAudioSessionCategoryOptionDefaultToSpeaker,
                error = error.ptr
            )
            session.setActive(true, error = error.ptr)
        }
    }

    private fun configurePlaybackSession() {
        val session = AVAudioSession.sharedInstance()
        memScoped {
            val error = alloc<ObjCObjectVar<NSError?>>()
            session.setCategory(category = AVAudioSessionCategoryPlayback, error = error.ptr)
            session.setActive(true, error = error.ptr)
        }
    }

    private fun ByteArray.toNSData(): NSData? {
        if (isEmpty()) return null
        return usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), size.toULong())
        }
    }

    private fun NSData.toByteArray(): ByteArray {
        val bytes = ByteArray(length.toInt())
        if (bytes.isNotEmpty()) {
            memcpy(bytes.refTo(0), this.bytes, length)
        }
        return bytes
    }

    private data class PendingRecordingRequest(
        val maxDurationSeconds: Int?,
        val onCompleted: (AudioRecordingResult) -> Unit,
        val onError: (Throwable) -> Unit
    )

    private companion object {
        const val AUDIO_BIT_RATE = 64_000
        const val AUDIO_SAMPLE_RATE = 44_100.0
        const val AUDIO_CHANNELS = 1
        const val TICKER_INTERVAL_MS = 250L
        const val AUDIO_EXTENSION = ".m4a"
        const val MIME_AUDIO_MP4 = "audio/mp4"
    }
}
