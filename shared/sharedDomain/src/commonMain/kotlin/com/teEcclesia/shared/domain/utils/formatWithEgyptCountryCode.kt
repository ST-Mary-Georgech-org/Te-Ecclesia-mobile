package com.teEcclesia.shared.domain.utils

fun String.formatWithEgyptCountryCode(): String =
    trim().let { if (it.startsWith("+")) it else "+2$it" }
