rootProject.name = "TeEcclesia"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

includeBuild("build-logic")

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

include(":teEcclesiaApp")
include(":androidShared")
include(":androidApp")
include(":androidAppKids")
include(":designSystem")
include(":shared:sharedData")
include(":shared:sharedDomain")
include(":identity:identityData")
include(":identity:identityDomain")
include(":identity:identityPresentation")
include(":identity:identityApi")
include(":home:homeApi")
include(":home:homePresentation")
include(":lookups:lookupsData")
include(":lookups:lookupsDomain")
include(":notifications:notificationsData")
include(":notifications:notificationsDomain")
include(":notifications:notificationsApi")
include(":notifications:notificationsPresentation")
include(":exams:examsApi")
include(":exams:examsDomain")
include(":exams:examsData")
include(":exams:examsPresentation")
include(":materials:materialsApi")
include(":materials:materialsDomain")
include(":materials:materialsData")
include(":materials:materialsPresentation")
include(":logging")
