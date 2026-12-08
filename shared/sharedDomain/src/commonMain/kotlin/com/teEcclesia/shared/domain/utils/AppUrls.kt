package com.teEcclesia.shared.domain.utils

object AppUrls {
    const val PRIVACY_POLICY = "https://st-mary-georgech-org.github.io/Te-Ecclesia-privacy-policy/"
    const val ACCOUNT_DELETION_FORM = "https://forms.gle/oAmWnuBQvFKX5q8bA"
    val MAIN_APP: String get() = getPlatformMainAppUrl()
    val KIDS_APP: String get() = getPlatformKidsAppUrl()
}

internal expect fun getPlatformMainAppUrl(): String
internal expect fun getPlatformKidsAppUrl(): String
