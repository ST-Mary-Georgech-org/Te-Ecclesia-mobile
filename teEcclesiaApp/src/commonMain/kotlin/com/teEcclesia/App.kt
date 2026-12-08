package com.teEcclesia

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.appEntryPoint.EntryPoint
import com.teEcclesia.designsystem.components.button.TextButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.navigation.effector.Effector
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.identity.domain.repository.SettingsRepository
import com.teEcclesia.identity.domain.util.AppLanguage
import com.teEcclesia.identity.domain.util.AppLocalizer
import com.teEcclesia.identity.domain.util.AppTheme
import com.teEcclesia.notifications.data.push.PushNotificationsInitializer
import com.teEcclesia.notifications.domain.util.NotificationClickState
import com.teEcclesia.util.SetSystemBarsAppearance
import com.teEcclesia.util.handleNotificationClick
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.reset
import kotlin.math.round

@Preview
@Composable
fun App(
    isSystemDarkTheme: Boolean = isSystemInDarkTheme(),
    settingsRepository: SettingsRepository = koinInject(),
    appLocalizer: AppLocalizer = koinInject(),
    effector: Effector = koinInject()
) {
    val coroutineScope = rememberCoroutineScope()
    val exceptionHandler = CoroutineExceptionHandler { _, _ -> }
    val urlHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        PushNotificationsInitializer.listenToNotifications(coroutineScope, exceptionHandler)

        NotificationClickState.consumePendingPayload()?.let { data ->
            handleNotificationClick(data, coroutineScope, exceptionHandler, effector, urlHandler::openUri)
        }

        NotificationClickState.clickFlow.collect { data ->
            handleNotificationClick(data, coroutineScope, exceptionHandler, effector, urlHandler::openUri)
        }
    }

    val currentTheme by settingsRepository.observeAppTheme().collectAsStateWithLifecycle()
    val currentLanguage by settingsRepository.observeAppLanguage().collectAsStateWithLifecycle()
    val currentDensityScale by settingsRepository.observeDensityScale().collectAsStateWithLifecycle()

    val isDarkTheme = when (currentTheme) {
        AppTheme.SYSTEM -> isSystemDarkTheme
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
    }

    val languageCode = if (currentLanguage == AppLanguage.DEFAULT) {
        appLocalizer.getDeviceLanguageIso()
    } else {
        currentLanguage.iso
    }

    val effectiveDensityScale = if (AppEnvironment.isDebug) currentDensityScale else 1f
    val systemDensity = LocalDensity.current

    Theme(
        language = languageCode,
        darkTheme = isDarkTheme,
        densityScale = effectiveDensityScale,
        content = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Theme.colorScheme.background)
                    .imePadding()
            ) {
                SetSystemBarsAppearance(currentTheme)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    EntryPoint()
                }
                if (AppEnvironment.isDebug) {
                    CompositionLocalProvider(LocalDensity provides systemDensity) {
                        DebugDensityBar(
                            densityScale = currentDensityScale,
                            onScaleChange = { scale ->
                                val rounded = round(scale * 100f) / 100f
                                coroutineScope.launch {
                                    settingsRepository.applyDensityScale(rounded)
                                }
                            },
                            onReset = {
                                coroutineScope.launch {
                                    settingsRepository.applyDensityScale(1f)
                                }
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun DebugDensityBar(
    densityScale: Float,
    onScaleChange: (Float) -> Unit,
    onReset: () -> Unit
) {
    Surface(
        color = Theme.colorScheme.surfaceContainerHighest,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${densityScale.formatScale()}x",
                style = Theme.typography.labelMedium,
                color = Theme.colorScheme.onSurface
            )
            Slider(
                value = densityScale.coerceIn(0.5f, 2.0f),
                onValueChange = onScaleChange,
                valueRange = 0.5f..2.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Theme.colorScheme.primary,
                    activeTrackColor = Theme.colorScheme.primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
            )
            TextButton(
                onClick = onReset,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text(
                    text = stringResource(Res.string.reset),
                    style = Theme.typography.labelMedium,
                    color = Theme.colorScheme.primary
                )
            }
        }
    }
}

private fun Float.formatScale(): String {
    val hundredths = round(this * 100f).toInt()
    val whole = hundredths / 100
    val frac = (hundredths % 100).toString().padStart(2, '0')
    return "$whole.$frac"
}
