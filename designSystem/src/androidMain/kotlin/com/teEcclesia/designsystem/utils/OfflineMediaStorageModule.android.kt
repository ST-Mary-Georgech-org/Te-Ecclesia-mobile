package com.teEcclesia.designsystem.utils

import org.koin.core.module.Module
import org.koin.dsl.module

actual val offlineMediaStorageModule: Module = module {
    single { OfflineMediaStorage(get()) }
}
