package com.teEcclesia.materials.presentation.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.teEcclesia.materials.api.AdminLevelActivityLogRoute
import com.teEcclesia.materials.api.AdminMaterialEditorRoute
import com.teEcclesia.materials.api.AdminMaterialInsightsRoute
import com.teEcclesia.materials.api.AdminStorageUsageRoute
import com.teEcclesia.materials.api.MaterialDetailsRoute
import com.teEcclesia.materials.api.MaterialsFeatureApi
import com.teEcclesia.materials.api.MyMaterialsRoute
import com.teEcclesia.materials.presentation.screen.adminLevelActivityLog.AdminLevelActivityLogScreen
import com.teEcclesia.materials.presentation.screen.adminLevelMaterials.AdminLevelMaterialsTabContentInternal
import com.teEcclesia.materials.presentation.screen.adminMaterialEditor.AdminMaterialEditorScreen
import com.teEcclesia.materials.presentation.screen.adminMaterialInsights.AdminMaterialInsightsScreen
import com.teEcclesia.materials.presentation.screen.adminStorageUsage.AdminStorageUsageScreen
import com.teEcclesia.materials.presentation.screen.materialDetails.MaterialDetailsScreen
import com.teEcclesia.materials.presentation.screen.myMaterials.MyMaterialsScreen
import com.teEcclesia.materials.presentation.screen.myMaterials.MyMaterialsTabContentInternal

class MaterialsFeatureApiImpl : MaterialsFeatureApi {
    override fun invoke(): (NavKey) -> NavEntry<NavKey> {
        return entryProvider {
            entry<MyMaterialsRoute> { MyMaterialsScreen() }
            entry<MaterialDetailsRoute> { key ->
                MaterialDetailsScreen(
                    materialId = key.materialId,
                    materialTitle = key.materialTitle
                )
            }
            entry<AdminMaterialEditorRoute> { key ->
                AdminMaterialEditorScreen(
                    levelId = key.levelId,
                    levelName = key.levelName,
                    materialId = key.materialId
                )
            }
            entry<AdminMaterialInsightsRoute> { key ->
                AdminMaterialInsightsScreen(
                    materialId = key.materialId,
                    materialTitle = key.materialTitle
                )
            }
            entry<AdminLevelActivityLogRoute> { key ->
                AdminLevelActivityLogScreen(
                    levelId = key.levelId,
                    levelName = key.levelName
                )
            }
            entry<AdminStorageUsageRoute> { AdminStorageUsageScreen() }
        }
    }

    @Composable
    override fun MyMaterialsTabContent(modifier: Modifier) {
        MyMaterialsTabContentInternal(modifier = modifier)
    }

    @Composable
    override fun AdminLevelMaterialsTabContent(
        levelId: Long,
        levelName: String,
        modifier: Modifier
    ) {
        AdminLevelMaterialsTabContentInternal(
            levelId = levelId,
            levelName = levelName,
            modifier = modifier
        )
    }
}
