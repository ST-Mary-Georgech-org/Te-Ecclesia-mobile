package com.teEcclesia.materials.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object MyMaterialsRoute : NavKey

@Serializable
data class MaterialDetailsRoute(
    val materialId: Long,
    val materialTitle: String
) : NavKey

@Serializable
data class AdminMaterialEditorRoute(
    val levelId: Long,
    val levelName: String,
    val materialId: Long? = null
) : NavKey

@Serializable
data class AdminMaterialInsightsRoute(
    val materialId: Long,
    val materialTitle: String
) : NavKey

@Serializable
data class AdminLevelActivityLogRoute(
    val levelId: Long,
    val levelName: String
) : NavKey

@Serializable
data object AdminStorageUsageRoute : NavKey
