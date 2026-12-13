package com.teEcclesia.designsystem.components.video

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PlatformVideoPlayer(
    source: String,
    modifier: Modifier = Modifier,
    onError: (Throwable) -> Unit = {}
)
