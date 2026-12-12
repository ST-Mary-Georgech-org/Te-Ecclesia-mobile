package com.teEcclesia.exams.presentation.security

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationUserDidTakeScreenshotNotification
import platform.UIKit.UIApplicationWillResignActiveNotification
import platform.UIKit.UIBlurEffect
import platform.UIKit.UIBlurEffectStyle
import platform.UIKit.UIPasteboard
import platform.UIKit.UIViewAutoresizingFlexibleHeight
import platform.UIKit.UIViewAutoresizingFlexibleWidth
import platform.UIKit.UIVisualEffectView
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformExamGuard(
    enabled: Boolean,
    preserveClipboardOnNextFocus: Boolean,
    onClipboardPreservedConsumed: () -> Unit,
    onBackPressed: () -> Unit,
    onReturnedFromBackground: () -> Unit,
    onScreenshotDetected: () -> Unit
) {
    val currentPreserveClipboard by rememberUpdatedState(preserveClipboardOnNextFocus)
    val currentOnClipboardPreservedConsumed by rememberUpdatedState(onClipboardPreservedConsumed)
    val currentOnReturnedFromBackground by rememberUpdatedState(onReturnedFromBackground)
    val currentOnScreenshotDetected by rememberUpdatedState(onScreenshotDetected)

    DisposableEffect(enabled) {
        if (!enabled) {
            return@DisposableEffect onDispose {}
        }

        clearSystemClipboard()
        val notificationCenter = NSNotificationCenter.defaultCenter
        var wasBackgrounded = false
        var privacyOverlay: UIVisualEffectView? = null

        val resignObserver = notificationCenter.addObserverForName(
            name = UIApplicationWillResignActiveNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) { _ ->
            wasBackgrounded = true
            if (privacyOverlay == null) {
                val window = findKeyWindow()
                if (window != null) {
                    val blurEffect = UIBlurEffect.effectWithStyle(
                        UIBlurEffectStyle.UIBlurEffectStyleRegular
                    )
                    val overlay = UIVisualEffectView(effect = blurEffect).apply {
                        setFrame(window.bounds)
                        autoresizingMask =
                            UIViewAutoresizingFlexibleWidth or UIViewAutoresizingFlexibleHeight
                    }
                    window.addSubview(overlay)
                    privacyOverlay = overlay
                }
            }
        }

        val activeObserver = notificationCenter.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) { _ ->
            privacyOverlay?.removeFromSuperview()
            privacyOverlay = null
            if (wasBackgrounded) {
                wasBackgrounded = false
                if (currentPreserveClipboard) {
                    currentOnClipboardPreservedConsumed()
                } else {
                    clearSystemClipboard()
                }
                currentOnReturnedFromBackground()
            }
        }

        val screenshotObserver = notificationCenter.addObserverForName(
            name = UIApplicationUserDidTakeScreenshotNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) { _ ->
            currentOnScreenshotDetected()
        }

        onDispose {
            notificationCenter.removeObserver(resignObserver)
            notificationCenter.removeObserver(activeObserver)
            notificationCenter.removeObserver(screenshotObserver)
            privacyOverlay?.removeFromSuperview()
            privacyOverlay = null
        }
    }
}

private fun clearSystemClipboard() {
    UIPasteboard.generalPasteboard.items = emptyList<Any>()
}

private fun findKeyWindow(): UIWindow? {
    val scenes = UIApplication.sharedApplication.connectedScenes
    for (scene in scenes) {
        val windowScene = scene as? UIWindowScene ?: continue
        val keyWindow = windowScene.windows
            .firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } as? UIWindow
        if (keyWindow != null) return keyWindow
        val firstWindow = windowScene.windows.firstOrNull() as? UIWindow
        if (firstWindow != null) return firstWindow
    }
    return null
}
