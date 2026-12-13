plugins {
    id("teecclesia.kmp.feature.presentation")
}

kotlin {
    android {
        namespace = "com.teEcclesia.identity.presentation"
        withHostTest {}
    }
    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.designSystem)
                implementation(projects.identity.identityDomain)
                implementation(projects.identity.identityApi)
                implementation(projects.lookups.lookupsDomain)
                implementation(projects.home.homeApi)
                implementation(projects.exams.examsApi)
                implementation(projects.materials.materialsApi)
                implementation(projects.notifications.notificationsApi)
                implementation(projects.notifications.notificationsDomain)
                implementation(projects.shared.sharedDomain)
                implementation(libs.filekit.compose)
                implementation(libs.filekit.dialogs)
                implementation(libs.filekit.core)
                implementation(libs.qr.kit)
            }
        }
        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${libs.versions.kotlinx.coroutines.test.get()}")
            }
        }
    }
}

dependencies {
    "androidRuntimeClasspath"(libs.compose.ui.tooling)
}
