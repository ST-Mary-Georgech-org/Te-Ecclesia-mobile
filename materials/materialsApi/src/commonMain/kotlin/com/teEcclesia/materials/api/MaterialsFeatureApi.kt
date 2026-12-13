package com.teEcclesia.materials.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey

@Stable
interface MaterialsFeatureApi {
    operator fun invoke(): (NavKey) -> NavEntry<NavKey>

    @Composable
    fun MyMaterialsTabContent(
        modifier: Modifier = Modifier
    )

    @Composable
    fun AdminLevelMaterialsTabContent(
        levelId: Long,
        levelName: String,
        modifier: Modifier = Modifier
    )
}
