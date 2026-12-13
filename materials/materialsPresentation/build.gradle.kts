plugins {
    id("teecclesia.kmp.feature.presentation")
}

kotlin {
    android {
        namespace = "com.teEcclesia.materials.presentation"
        withHostTest {}
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.designSystem)
                implementation(projects.materials.materialsDomain)
                implementation(projects.materials.materialsApi)
                implementation(projects.exams.examsDomain)
                implementation(projects.exams.examsApi)
                implementation(projects.identity.identityDomain)
                implementation(projects.lookups.lookupsDomain)
                implementation(projects.shared.sharedDomain)
                implementation(libs.coil.compose)
                implementation(libs.filekit.compose)
                implementation(libs.filekit.dialogs)
                implementation(libs.filekit.core)
            }
        }
        androidMain {
            dependencies {
                implementation(libs.androidx.activity.compose)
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
