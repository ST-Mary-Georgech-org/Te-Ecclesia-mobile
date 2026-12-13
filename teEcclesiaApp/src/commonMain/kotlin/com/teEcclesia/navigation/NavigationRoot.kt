package com.teEcclesia.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.api.ExamsFeatureApi
import com.teEcclesia.forceUpdate.ForceUpdateScreen
import com.teEcclesia.home.api.HomeFeatureApi
import com.teEcclesia.identity.api.ForceUpdateRoute
import com.teEcclesia.identity.api.IdentityFeatureApi
import com.teEcclesia.materials.api.MaterialsFeatureApi
import com.teEcclesia.notifications.api.NotificationsFeatureApi
import org.koin.compose.koinInject

@Composable
fun NavigationRoot(
    backStack: NavBackStack<NavKey>,
    identityFeatureApi: IdentityFeatureApi = koinInject(),
    homeFeatureApi: HomeFeatureApi = koinInject(),
    notificationsFeatureApi: NotificationsFeatureApi = koinInject(),
    examsFeatureApi: ExamsFeatureApi = koinInject(),
    materialsFeatureApi: MaterialsFeatureApi = koinInject(),
) {
    NavDisplay(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background),
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        sceneStrategy = DialogSceneStrategy(),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        popTransitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        predictivePopTransitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        entryProvider = remember {
            val appEntryProvider = entryProvider<NavKey> {
                entry<ForceUpdateRoute> { key ->
                    ForceUpdateScreen(minVersion = key.minVersion)
                }
            }
            appEntryProvider + identityFeatureApi() + homeFeatureApi() + notificationsFeatureApi() + examsFeatureApi() + materialsFeatureApi()
        },
    )
}

private operator fun <T : Any> ((T) -> NavEntry<T>).plus(
    other: (T) -> NavEntry<T>
): (T) -> NavEntry<T> = { key ->
    try {
        this(key)
    } catch (_: IllegalStateException) {
        other(key)
    }
}