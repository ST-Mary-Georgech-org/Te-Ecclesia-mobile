import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.teEcclesia.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        consumerProguardFiles("proguard-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    api(projects.teEcclesiaApp)
    api(projects.designSystem)
    api(projects.identity.identityDomain)
    api(libs.androidx.activity.compose)
    api(libs.androidx.core.splashscreen)
    api(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    api(libs.filekit.compose)

    api(libs.koin.android)
    api(libs.koin.core)
    api(libs.mmkv)
    api(libs.kmpnotifier)
    api(libs.firebase.analytics)
    api(libs.firebase.crashlytics)
}
