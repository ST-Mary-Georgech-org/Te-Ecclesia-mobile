plugins {
    id("teecclesia.kmp.feature.data")
}

kotlin {
    android {
        namespace = "com.teEcclesia.identity.data"
        withHostTest {}
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.identity.identityDomain)
                implementation(projects.shared.sharedData)
                implementation(projects.shared.sharedDomain)
                implementation(projects.lookups.lookupsData)
                implementation(projects.logging)
            }
        }
        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${libs.versions.kotlinx.coroutines.test.get()}")
                implementation(libs.ktor.client.mock)
            }
        }
    }
}