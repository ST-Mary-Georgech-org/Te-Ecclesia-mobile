plugins {
    id("teecclesia.kmp.feature.domain")
}

kotlin {
    android {
        namespace = "com.teEcclesia.exams.domain"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.shared.sharedDomain)
                implementation(projects.lookups.lookupsDomain)
            }
        }
    }
}

