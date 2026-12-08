package com.teEcclesia.exams.presentation.security

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformExamGuard(
    enabled: Boolean,
    onBackPressed: () -> Unit,
    onReturnedFromBackground: () -> Unit,
    onScreenshotDetected: () -> Unit
)
