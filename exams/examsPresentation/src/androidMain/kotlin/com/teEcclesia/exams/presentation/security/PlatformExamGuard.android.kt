package com.teEcclesia.exams.presentation.security

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.ViewTreeObserver
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
actual fun PlatformExamGuard(
    enabled: Boolean,
    preserveClipboardOnNextFocus: Boolean,
    onClipboardPreservedConsumed: () -> Unit,
    onBackPressed: () -> Unit,
    onReturnedFromBackground: () -> Unit,
    onScreenshotDetected: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentPreserveClipboard by rememberUpdatedState(preserveClipboardOnNextFocus)
    val currentOnClipboardPreservedConsumed by rememberUpdatedState(onClipboardPreservedConsumed)
    val currentOnBackPressed by rememberUpdatedState(onBackPressed)
    val currentOnReturnedFromBackground by rememberUpdatedState(onReturnedFromBackground)

    BackHandler(enabled = enabled) { currentOnBackPressed() }

    DisposableEffect(enabled, activity) {
        val window = activity?.window
        if (enabled) window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            if (enabled && window != null) window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    DisposableEffect(enabled, activity) {
        val decorView = activity?.window?.decorView
        if (!enabled || decorView == null) return@DisposableEffect onDispose {}

        val listener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) {
                if (currentPreserveClipboard) {
                    currentOnClipboardPreservedConsumed()
                } else {
                    clearSystemClipboard(context)
                }
            }
        }
        decorView.viewTreeObserver.addOnWindowFocusChangeListener(listener)

        if (decorView.hasWindowFocus() && !currentPreserveClipboard) {
            clearSystemClipboard(context)
        }

        onDispose {
            decorView.viewTreeObserver.removeOnWindowFocusChangeListener(listener)
        }
    }

    DisposableEffect(lifecycleOwner, enabled, activity) {
        if (!enabled) return@DisposableEffect onDispose {}

        var wasBackgrounded = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (activity?.isChangingConfigurations != true) wasBackgrounded = true
                }
                Lifecycle.Event.ON_START -> {
                    if (wasBackgrounded) {
                        wasBackgrounded = false
                        currentOnReturnedFromBackground()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

private fun clearSystemClipboard(context: Context) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            clipboard.clearPrimaryClip()
        } else {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
        }
        android.util.Log.d("ExamGuard", "hasPrimaryClip=${clipboard.hasPrimaryClip()}")
    } catch (e: SecurityException) {
        android.util.Log.e("ExamGuard", "clipboard denied", e)
    }
}
private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
