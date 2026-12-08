package com.teEcclesia.designsystem.components.copticKeyboard

fun appendCopticText(current: String, addition: String, maxChars: Int = Int.MAX_VALUE): String {
    val combined = current + addition
    return if (combined.length <= maxChars) combined else current
}

fun backspaceCopticText(current: String): String {
    if (current.isEmpty()) return current
    val last = current.last()
    return if (last.isLowSurrogate() && current.length >= 2) {
        current.dropLast(2)
    } else {
        current.dropLast(1)
    }
}
