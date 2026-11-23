plugins {
    id("teecclesia.kmp.feature.presentation")
}

kotlin {
    android {
        namespace = "com.teEcclesia.exams.presentation"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.designSystem)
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
    }
}

dependencies {
    "androidRuntimeClasspath"(libs.compose.ui.tooling)
}

