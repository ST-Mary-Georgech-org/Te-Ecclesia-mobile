package com.teEcclesia

import android.app.ActivityManager
import android.app.Application
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.teEcclesia.notifications.data.push.PushNotificationsInitializer
import com.tencent.mmkv.MMKV
import org.koin.android.ext.koin.androidContext

data class AndroidAppConfig(
    val baseUrl: String,
    val versionName: String,
    val isDebug: Boolean,
    val isKidsVersion: Boolean,
    val isCameraSupported: Boolean
)

abstract class BaseTeEcclesiaApp : Application() {

    protected abstract fun createAppConfig(): AndroidAppConfig

    override fun onCreate() {
        super.onCreate()
        val config = createAppConfig()

        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!config.isDebug)

        try {
            MMKV.initialize(this)
        } catch (_: Throwable) { }

        val is32BitOS = !android.os.Process.is64Bit()
        val activityManager = getSystemService(ACTIVITY_SERVICE) as? ActivityManager
        val isLowRam = activityManager?.isLowRamDevice == true

        if (is32BitOS || isLowRam) {
            System.setProperty("org.jetbrains.skiko.renderApi", "OPENGL")
        }

        AppEnvironment.internalBaseUrl = config.baseUrl
        AppEnvironment.internalVersionName = config.versionName
        AppEnvironment.internalIsDebug = config.isDebug
        AppEnvironment.internalIsKidsVersion = config.isKidsVersion
        AppEnvironment.internalIsCameraSupported = config.isCameraSupported

        initKoin {
            androidContext(this@BaseTeEcclesiaApp)
        }

        PushNotificationsInitializer.initialize(showPushNotification = true)
    }
}
