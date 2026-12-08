package com.teEcclesia.designsystem.theme.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.teEcclesia.designsystem.theme.color.scheme.DarkColorScheme
import com.teEcclesia.designsystem.theme.color.scheme.LightColorScheme
import com.teEcclesia.designsystem.theme.typography.LocalTypography
import androidx.compose.material3.Typography
import androidx.compose.ui.platform.LocalLocale
import com.teEcclesia.designsystem.theme.typography.createThemeTypography
import com.teEcclesia.designsystem.utils.AppLanguage

internal val LocalColorScheme = staticCompositionLocalOf { LightColorScheme }
internal val LocalIsDarkTheme = staticCompositionLocalOf<Boolean?> { null }

@Composable
fun Theme(
    language: String = LocalLocale.current.language,
    darkTheme: Boolean = isSystemInDarkTheme(),
    densityScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val colorScheme = remember(darkTheme) { if (darkTheme) DarkColorScheme else LightColorScheme }
    val typography = createThemeTypography()

    val layoutDirection = remember(language) {
        if (language.lowercase()
                .startsWith("en") || language == AppLanguage.English.iso
        ) LayoutDirection.Ltr else LayoutDirection.Rtl
    }

    val baseDensity = LocalDensity.current
    val density = remember(baseDensity, densityScale) {
        if (densityScale == 1f) {
            baseDensity
        } else {
            Density(
                density = baseDensity.density * densityScale,
                fontScale = baseDensity.fontScale
            )
        }
    }

    CompositionLocalProvider(
        LocalColorScheme provides colorScheme,
        LocalTypography provides typography,
        LocalIsDarkTheme provides darkTheme,
        LocalLayoutDirection provides layoutDirection,
        LocalDensity provides density,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

object Theme {
    val colorScheme: ColorScheme
        @Composable @ReadOnlyComposable get() = LocalColorScheme.current

    val typography: Typography
        @Composable @ReadOnlyComposable get() = LocalTypography.current

    val isDarkTheme: Boolean
        @Composable @ReadOnlyComposable get() = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
}