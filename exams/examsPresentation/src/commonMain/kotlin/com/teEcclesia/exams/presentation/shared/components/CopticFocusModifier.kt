package com.teEcclesia.exams.presentation.shared.components

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

fun Modifier.copticFocusTarget(
    isCopticKeyboardEnabled: Boolean,
    isActiveTarget: Boolean,
    onFocused: () -> Unit
): Modifier = composed {
    val focusRequester = remember { FocusRequester() }
    if (isCopticKeyboardEnabled && isActiveTarget) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }
    this
        .focusRequester(focusRequester)
        .onFocusChanged { focusState ->
            if (focusState.isFocused) {
                onFocused()
            }
        }
}
