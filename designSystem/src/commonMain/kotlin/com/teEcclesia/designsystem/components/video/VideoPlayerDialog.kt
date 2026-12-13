package com.teEcclesia.designsystem.components.video

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_occurred
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.ic_error
import teecclesia.designsystem.generated.resources.retry

@Composable
fun VideoPlayerDialog(
    isVisible: Boolean,
    source: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    isLoading: Boolean = false,
    isError: Boolean = false,
    onRetry: (() -> Unit)? = null
) {
    if (!isVisible || (source.isNullOrBlank() && !isLoading && !isError)) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        VideoPlayerDialogContent(
            source = source,
            onDismiss = onDismiss,
            title = title,
            isLoading = isLoading,
            isError = isError,
            onRetry = onRetry,
            modifier = modifier
        )
    }
}

@Composable
fun VideoPlayerDialogContent(
    source: String?,
    onDismiss: () -> Unit,
    title: String?,
    isLoading: Boolean,
    isError: Boolean,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var retryKey by remember(source) { mutableStateOf(0) }
    var playbackError by remember(source, retryKey) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center
    ) {
        when {
            isError || playbackError -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_error),
                        contentDescription = null,
                        tint = Theme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = stringResource(Res.string.error_occurred),
                        style = Theme.typography.bodyMedium,
                        color = Color.White
                    )
                    if (onRetry != null || playbackError) {
                        AppButton(
                            text = stringResource(Res.string.retry),
                            onClick = {
                                if (playbackError) {
                                    retryKey++
                                }
                                if (isError) {
                                    onRetry?.invoke()
                                }
                            },
                            type = AppButtonType.Primary,
                            modifier = Modifier.width(140.dp)
                        )
                    }
                }
            }

            isLoading || source.isNullOrBlank() -> {
                CircularProgressIndicator(
                    color = Theme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            else -> {
                key(retryKey) {
                    PlatformVideoPlayer(
                        source = source,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 64.dp),
                        onError = {
                            playbackError = true
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = Theme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(modifier = Modifier.weight(1f))
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickableNoRipple(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_close),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun VideoPlayerDialogContentPreview() {
    Theme(darkTheme = Theme.isDarkTheme) {
        Preview(darkTheme = Theme.isDarkTheme) {
            VideoPlayerDialogContent(
                source = null,
                onDismiss = {},
                title = "Deacons Hymn Lesson",
                isLoading = true,
                isError = false,
                onRetry = {}
            )
        }
    }
}
