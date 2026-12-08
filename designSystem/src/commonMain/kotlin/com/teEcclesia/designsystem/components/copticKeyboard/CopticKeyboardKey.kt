package com.teEcclesia.designsystem.components.copticKeyboard

sealed interface CopticKeyboardKey {
    data class Character(
        val lower: String,
        val upper: String = lower,
        val weight: Float = 1f
    ) : CopticKeyboardKey

    data class Diacritic(
        val combiningChar: String,
        val displayLabel: String
    ) : CopticKeyboardKey

    data object Shift : CopticKeyboardKey
    data object Backspace : CopticKeyboardKey
    data object Space : CopticKeyboardKey
    data object ModeSwitch : CopticKeyboardKey
    data object SystemKeyboard : CopticKeyboardKey
    data object Enter : CopticKeyboardKey
    data object Done : CopticKeyboardKey
}
