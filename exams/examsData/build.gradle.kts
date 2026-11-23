plugins {
    id("teecclesia.kmp.feature.data")
}

kotlin {
    android {
        namespace = "com.teEcclesia.exams.data"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.exams.examsDomain)
            api(projects.shared.sharedDomain)
            implementation(projects.shared.sharedData)
            implementation(projects.designSystem)
            implementation(libs.compose.resources)
        }
    }
}

