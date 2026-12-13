package com.teEcclesia.designsystem.components.video

import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

@Composable
actual fun PlatformVideoPlayer(
    source: String,
    modifier: Modifier,
    onError: (Throwable) -> Unit
) {
    val context = LocalContext.current
    val currentOnError by rememberUpdatedState(onError)

    val videoUri = remember(source) {
        if (
            source.startsWith("http://", ignoreCase = true) ||
            source.startsWith("https://", ignoreCase = true) ||
            source.startsWith("content://", ignoreCase = true) ||
            source.startsWith("file://", ignoreCase = true)
        ) {
            Uri.parse(source)
        } else {
            Uri.fromFile(File(source))
        }
    }

    val videoView = remember(context) {
        VideoView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
        }
    }

    DisposableEffect(videoView) {
        onDispose {
            videoView.stopPlayback()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val container = FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            val controller = MediaController(ctx).apply {
                setAnchorView(videoView)
            }
            videoView.setMediaController(controller)
            videoView.setOnPreparedListener {
                videoView.start()
            }
            videoView.setOnErrorListener { _, what, extra ->
                currentOnError(IllegalStateException("Video playback error ($what, $extra)"))
                true
            }
            container.addView(videoView)
            container
        },
        update = {
            if (videoView.tag != videoUri) {
                videoView.tag = videoUri
                videoView.setVideoURI(videoUri)
            }
        }
    )
}
