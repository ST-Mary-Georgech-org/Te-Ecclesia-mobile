package com.teEcclesia.designsystem.components.copticKeyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import kotlinx.coroutines.awaitCancellation

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DisablePlatformSoftwareKeyboard(
    disabled: Boolean,
    content: @Composable () -> Unit
) {
    val interceptor = remember(disabled) {
        PlatformTextInputInterceptor { request, nextHandler ->
            if (disabled) {
                awaitCancellation()
            } else {
                nextHandler.startInputMethod(request)
            }
        }
    }
    InterceptPlatformTextInput(
        interceptor = interceptor,
        content = content
    )
}
