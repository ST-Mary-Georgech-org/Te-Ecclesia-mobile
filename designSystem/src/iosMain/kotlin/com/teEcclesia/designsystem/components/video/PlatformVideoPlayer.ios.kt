package com.teEcclesia.designsystem.components.video

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitViewController
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVKit.AVPlayerViewController
import platform.Foundation.NSURL

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformVideoPlayer(
    source: String,
    modifier: Modifier,
    onError: (Throwable) -> Unit
) {
    val currentOnError by rememberUpdatedState(onError)

    val playerUrl = remember(source) {
        if (
            source.startsWith("http://", ignoreCase = true) ||
            source.startsWith("https://", ignoreCase = true) ||
            source.startsWith("file://", ignoreCase = true)
        ) {
            NSURL.URLWithString(source)
        } else {
            NSURL.fileURLWithPath(source)
        }
    }

    val player = remember(playerUrl) {
        playerUrl?.let { AVPlayer.playerWithURL(it) }
    }

    if (player == null) {
        LaunchedEffect(source) {
            currentOnError(IllegalArgumentException("Invalid video source"))
        }
        return
    }

    val controller = remember(player) {
        AVPlayerViewController().apply {
            this.player = player
            showsPlaybackControls = true
        }
    }

    DisposableEffect(player) {
        player.play()
        onDispose {
            player.pause()
            player.replaceCurrentItemWithPlayerItem(null)
        }
    }

    UIKitViewController(
        factory = { controller },
        modifier = modifier
    )
}
