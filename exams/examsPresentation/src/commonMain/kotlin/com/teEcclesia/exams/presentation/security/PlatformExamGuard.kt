package com.teEcclesia.exams.presentation.security

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformExamGuard(
    enabled: Boolean,
    preserveClipboardOnNextFocus: Boolean,
    onClipboardPreservedConsumed: () -> Unit,
    onBackPressed: () -> Unit,
    onReturnedFromBackground: () -> Unit,
    onScreenshotDetected: () -> Unit
)
