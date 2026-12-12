package com.teEcclesia.di

import com.teEcclesia.appEntryPoint.MainEntryViewModel
import com.teEcclesia.AppEnvironment
import com.teEcclesia.designsystem.navigation.ResultStore
import com.teEcclesia.designsystem.navigation.SnackBarManager
import com.teEcclesia.designsystem.navigation.effector.Effector
import com.teEcclesia.designsystem.navigation.effector.EffectorImpl
import com.teEcclesia.designsystem.navigation.getDispatcherProvider
import com.teEcclesia.forceUpdate.ForceUpdateViewModel
import com.teEcclesia.manager.SessionManagerImpl
import com.teEcclesia.shared.domain.manager.SessionManager
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

const val APP_VERSION = "appVersion"
val appModule = module {
    single(named(APP_VERSION)) { AppEnvironment.versionName }
    single {
        AppFlavorConfig(
            isDebug = AppEnvironment.isDebug,
            isKidsVersion = AppEnvironment.isKidsVersion,
            isCameraSupported = AppEnvironment.isCameraSupported,
            isIdentityDocumentUploadEnabled = false
        )
    }
    single { SnackBarManager() }
    single { getDispatcherProvider() }
    viewModelOf(::MainEntryViewModel)
    viewModel { (minVersion: String?) ->
        ForceUpdateViewModel(
            minVersion = minVersion,
            currentVersion = get(named(APP_VERSION)),
            appFlavorConfig = get()
        )
    }
    singleOf(::EffectorImpl) bind Effector::class
    singleOf(::SessionManagerImpl) bind SessionManager::class
    singleOf(::ResultStore)
}

