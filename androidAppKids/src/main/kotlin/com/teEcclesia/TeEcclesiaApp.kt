package com.teEcclesia

class TeEcclesiaApp : BaseTeEcclesiaApp() {
    override fun createAppConfig() = AndroidAppConfig(
        baseUrl = BuildConfig.BASE_URL,
        versionName = BuildConfig.VERSION_NAME,
        isDebug = BuildConfig.DEBUG,
        isKidsVersion = BuildConfig.IS_KIDS_VERSION,
        isCameraSupported = BuildConfig.IS_CAMERA_ENABLED
    )
}
