package com.teEcclesia.forceUpdate

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import com.teEcclesia.shared.domain.utils.AppUrls

class ForceUpdateViewModel(
    minVersion: String?,
    currentVersion: String,
    appFlavorConfig: AppFlavorConfig
) : BaseViewModel<ForceUpdateUiState>(
    ForceUpdateUiState(
        currentVersion = currentVersion,
        minVersion = minVersion,
        storeUrl = if (appFlavorConfig.isKidsVersion) AppUrls.KIDS_APP else AppUrls.MAIN_APP
    )
)
