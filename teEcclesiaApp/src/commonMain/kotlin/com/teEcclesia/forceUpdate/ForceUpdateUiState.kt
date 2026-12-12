package com.teEcclesia.forceUpdate

data class ForceUpdateUiState(
    val currentVersion: String = "",
    val minVersion: String? = null,
    val storeUrl: String = ""
)
