plugins {
    id("teecclesia.kmp.feature.domain")
}

kotlin {
    android {
        namespace = "com.teEcclesia.materials.domain"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.shared.sharedDomain)
                api(projects.exams.examsDomain)
            }
        }
    }
}
