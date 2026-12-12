package com.teEcclesia.identity.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ForceUpdateRoute(
    val minVersion: String? = null
) : NavKey
