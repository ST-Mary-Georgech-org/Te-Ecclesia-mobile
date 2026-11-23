package com.teEcclesia.designsystem.navigation

import androidx.compose.runtime.staticCompositionLocalOf

val LocalNavigateBack = staticCompositionLocalOf<(() -> Unit)?> { null }
