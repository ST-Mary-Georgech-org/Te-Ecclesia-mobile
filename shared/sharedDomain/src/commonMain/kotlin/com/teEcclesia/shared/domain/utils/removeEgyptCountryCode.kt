package com.teEcclesia.shared.domain.utils

fun String.removeEgyptCountryCode(): String =
    if (startsWith("+201")) removePrefix("+2") else this
