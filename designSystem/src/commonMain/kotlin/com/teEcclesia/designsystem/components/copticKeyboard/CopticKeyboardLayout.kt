package com.teEcclesia.designsystem.components.copticKeyboard

object CopticKeyboardLayout {

    val diacriticsAndExtraRow: List<CopticKeyboardKey> = listOf(
        CopticKeyboardKey.Diacritic(combiningChar = "\u0300", displayLabel = "\u25CC\u0300"),
        CopticKeyboardKey.Diacritic(combiningChar = "\u0304", displayLabel = "\u25CC\u0304"),
        CopticKeyboardKey.Character(lower = "\u03E9", upper = "\u03E8"),
        CopticKeyboardKey.Character(lower = "\u03E7", upper = "\u03E6"),
        CopticKeyboardKey.Character(lower = "\u03ED", upper = "\u03EC"),
        CopticKeyboardKey.Character(lower = "\u03EF", upper = "\u03EE"),
        CopticKeyboardKey.Character(lower = "\u2CAF", upper = "\u2CAE"),
        CopticKeyboardKey.Character(lower = "\u2CC9", upper = "\u2CC8"),
        CopticKeyboardKey.Character(lower = "\u00B7", upper = ":"),
        CopticKeyboardKey.Character(lower = "\u2CFD", upper = "\u2CFE")
    )

    val letterRows: List<List<CopticKeyboardKey>> = listOf(
        listOf(
            CopticKeyboardKey.Character(lower = "\u2CAD", upper = "\u2CAC"),
            CopticKeyboardKey.Character(lower = "\u2CB1", upper = "\u2CB0"),
            CopticKeyboardKey.Character(lower = "\u2C89", upper = "\u2C88"),
            CopticKeyboardKey.Character(lower = "\u2CA3", upper = "\u2CA2"),
            CopticKeyboardKey.Character(lower = "\u2CA7", upper = "\u2CA6"),
            CopticKeyboardKey.Character(lower = "\u2CA9", upper = "\u2CA8"),
            CopticKeyboardKey.Character(lower = "\u2C91", upper = "\u2C90"),
            CopticKeyboardKey.Character(lower = "\u2C93", upper = "\u2C92"),
            CopticKeyboardKey.Character(lower = "\u2C9F", upper = "\u2C9E"),
            CopticKeyboardKey.Character(lower = "\u2CA1", upper = "\u2CA0")
        ),
        listOf(
            CopticKeyboardKey.Character(lower = "\u2C81", upper = "\u2C80"),
            CopticKeyboardKey.Character(lower = "\u2CA5", upper = "\u2CA4"),
            CopticKeyboardKey.Character(lower = "\u2C87", upper = "\u2C86"),
            CopticKeyboardKey.Character(lower = "\u2CAB", upper = "\u2CAA"),
            CopticKeyboardKey.Character(lower = "\u2C85", upper = "\u2C84"),
            CopticKeyboardKey.Character(lower = "\u2C8F", upper = "\u2C8E"),
            CopticKeyboardKey.Character(lower = "\u03EB", upper = "\u03EA"),
            CopticKeyboardKey.Character(lower = "\u2C95", upper = "\u2C94"),
            CopticKeyboardKey.Character(lower = "\u2C97", upper = "\u2C96")
        ),
        listOf(
            CopticKeyboardKey.Shift,
            CopticKeyboardKey.Character(lower = "\u2C8D", upper = "\u2C8C"),
            CopticKeyboardKey.Character(lower = "\u2C9D", upper = "\u2C9C"),
            CopticKeyboardKey.Character(lower = "\u03E3", upper = "\u03E2"),
            CopticKeyboardKey.Character(lower = "\u03E5", upper = "\u03E4"),
            CopticKeyboardKey.Character(lower = "\u2C83", upper = "\u2C82"),
            CopticKeyboardKey.Character(lower = "\u2C9B", upper = "\u2C9A"),
            CopticKeyboardKey.Character(lower = "\u2C99", upper = "\u2C98"),
            CopticKeyboardKey.Backspace
        )
    )

    val numericRows: List<List<CopticKeyboardKey>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
            .map { CopticKeyboardKey.Character(lower = it) },
        listOf("-", "/", ":", ";", "(", ")", "\u00AB", "\u00BB", "\"", "'")
            .map { CopticKeyboardKey.Character(lower = it) },
        listOf(
            CopticKeyboardKey.ModeSwitch,
            CopticKeyboardKey.Character(lower = "."),
            CopticKeyboardKey.Character(lower = ","),
            CopticKeyboardKey.Character(lower = "?"),
            CopticKeyboardKey.Character(lower = "!"),
            CopticKeyboardKey.Character(lower = "+"),
            CopticKeyboardKey.Character(lower = "="),
            CopticKeyboardKey.Backspace
        )
    )

    fun bottomRow(supportsNewLine: Boolean): List<CopticKeyboardKey> = listOf(
        CopticKeyboardKey.ModeSwitch,
        CopticKeyboardKey.SystemKeyboard,
        CopticKeyboardKey.Space,
        if (supportsNewLine) CopticKeyboardKey.Enter else CopticKeyboardKey.Done
    )
}
