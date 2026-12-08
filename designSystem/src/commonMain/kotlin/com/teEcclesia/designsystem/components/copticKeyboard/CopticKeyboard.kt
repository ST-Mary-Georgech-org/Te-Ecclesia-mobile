package com.teEcclesia.designsystem.components.copticKeyboard

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.rememberCopticFontFamily
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.coptic_keyboard_done_label
import teecclesia.designsystem.generated.resources.coptic_keyboard_spacebar_label
import teecclesia.designsystem.generated.resources.coptic_keyboard_switch_system_label
import teecclesia.designsystem.generated.resources.ic_globe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

private const val BACKSPACE_INITIAL_DELAY_MS = 400L
private const val BACKSPACE_REPEAT_INTERVAL_MS = 65L
private const val BACKSPACE_FAST_INTERVAL_MS = 35L
private val BACKSPACE_ACCELERATION_THRESHOLD = 1500.milliseconds
private val KeyShape = RoundedCornerShape(8.dp)

@Composable
fun CopticKeyboard(
    onCharacterInput: (String) -> Unit,
    onBackspace: () -> Unit,
    onSwitchToSystemKeyboard: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    supportsNewLine: Boolean = false
) {
    val copticFontFamily = rememberCopticFontFamily()
    val typography = Theme.typography
    val copticKeyTextStyle = remember(typography, copticFontFamily) {
        typography.titleMedium.copy(fontFamily = copticFontFamily)
    }
    val actionIconTextStyle = remember(typography) {
        typography.titleLarge.copy(fontSize = 21.sp)
    }
    val enterIconTextStyle = remember(typography) {
        typography.titleLarge.copy(fontSize = 25.sp)
    }
    val modeCopticTextStyle = remember(typography, copticFontFamily) {
        typography.labelLarge.copy(fontFamily = copticFontFamily)
    }
    var isShiftActive by remember { mutableStateOf(false) }
    var isNumericMode by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(Theme.colorScheme.surfaceVariant)
                .border(1.dp, Theme.colorScheme.outlineVariant)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!isNumericMode) {
                KeyboardKeyRow(
                    keys = CopticKeyboardLayout.diacriticsAndExtraRow,
                    isShiftActive = isShiftActive,
                    isNumericMode = false,
                    copticKeyTextStyle = copticKeyTextStyle,
                    actionIconTextStyle = actionIconTextStyle,
                    enterIconTextStyle = enterIconTextStyle,
                    modeCopticTextStyle = modeCopticTextStyle,
                    onKeyClick = { key ->
                        handleKeyClick(
                            key = key,
                            isShiftActive = isShiftActive,
                            onToggleShift = { isShiftActive = !isShiftActive },
                            onToggleNumeric = { isNumericMode = !isNumericMode },
                            onCharacterInput = onCharacterInput,
                            onBackspace = onBackspace,
                            onSwitchToSystemKeyboard = onSwitchToSystemKeyboard,
                            onDone = onDone
                        )
                    }
                )
            }

            val rows = if (isNumericMode) {
                CopticKeyboardLayout.numericRows
            } else {
                CopticKeyboardLayout.letterRows
            }

            rows.forEach { rowKeys ->
                KeyboardKeyRow(
                    keys = rowKeys,
                    isShiftActive = isShiftActive,
                    isNumericMode = isNumericMode,
                    copticKeyTextStyle = copticKeyTextStyle,
                    actionIconTextStyle = actionIconTextStyle,
                    enterIconTextStyle = enterIconTextStyle,
                    modeCopticTextStyle = modeCopticTextStyle,
                    onKeyClick = { key ->
                        handleKeyClick(
                            key = key,
                            isShiftActive = isShiftActive,
                            onToggleShift = { isShiftActive = !isShiftActive },
                            onToggleNumeric = { isNumericMode = !isNumericMode },
                            onCharacterInput = onCharacterInput,
                            onBackspace = onBackspace,
                            onSwitchToSystemKeyboard = onSwitchToSystemKeyboard,
                            onDone = onDone
                        )
                    }
                )
            }

            KeyboardKeyRow(
                keys = CopticKeyboardLayout.bottomRow(supportsNewLine),
                isShiftActive = isShiftActive,
                isNumericMode = isNumericMode,
                copticKeyTextStyle = copticKeyTextStyle,
                actionIconTextStyle = actionIconTextStyle,
                enterIconTextStyle = enterIconTextStyle,
                modeCopticTextStyle = modeCopticTextStyle,
                onKeyClick = { key ->
                    handleKeyClick(
                        key = key,
                        isShiftActive = isShiftActive,
                        onToggleShift = { isShiftActive = !isShiftActive },
                        onToggleNumeric = { isNumericMode = !isNumericMode },
                        onCharacterInput = onCharacterInput,
                        onBackspace = onBackspace,
                        onSwitchToSystemKeyboard = onSwitchToSystemKeyboard,
                        onDone = onDone
                    )
                }
            )
        }
    }
}

private fun handleKeyClick(
    key: CopticKeyboardKey,
    isShiftActive: Boolean,
    onToggleShift: () -> Unit,
    onToggleNumeric: () -> Unit,
    onCharacterInput: (String) -> Unit,
    onBackspace: () -> Unit,
    onSwitchToSystemKeyboard: () -> Unit,
    onDone: () -> Unit
) {
    when (key) {
        is CopticKeyboardKey.Character -> {
            val value = if (isShiftActive) key.upper else key.lower
            onCharacterInput(value)
        }

        is CopticKeyboardKey.Diacritic -> {
            onCharacterInput(key.combiningChar)
        }

        CopticKeyboardKey.Shift -> onToggleShift()
        CopticKeyboardKey.Backspace -> onBackspace()
        CopticKeyboardKey.Space -> onCharacterInput(" ")
        CopticKeyboardKey.ModeSwitch -> onToggleNumeric()
        CopticKeyboardKey.SystemKeyboard -> onSwitchToSystemKeyboard()
        CopticKeyboardKey.Enter -> onCharacterInput("\n")
        CopticKeyboardKey.Done -> onDone()
    }
}

@Composable
private fun KeyboardKeyRow(
    keys: List<CopticKeyboardKey>,
    isShiftActive: Boolean,
    isNumericMode: Boolean,
    copticKeyTextStyle: TextStyle,
    actionIconTextStyle: TextStyle,
    enterIconTextStyle: TextStyle,
    modeCopticTextStyle: TextStyle,
    onKeyClick: (CopticKeyboardKey) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        keys.forEach { key ->
            KeyboardKeyButton(
                key = key,
                isShiftActive = isShiftActive,
                isNumericMode = isNumericMode,
                copticKeyTextStyle = copticKeyTextStyle,
                actionIconTextStyle = actionIconTextStyle,
                enterIconTextStyle = enterIconTextStyle,
                modeCopticTextStyle = modeCopticTextStyle,
                onClick = { onKeyClick(key) }
            )
        }
    }
}

@Composable
private fun RowScope.KeyboardKeyButton(
    key: CopticKeyboardKey,
    isShiftActive: Boolean,
    isNumericMode: Boolean,
    copticKeyTextStyle: TextStyle,
    actionIconTextStyle: TextStyle,
    enterIconTextStyle: TextStyle,
    modeCopticTextStyle: TextStyle,
    onClick: () -> Unit
) {
    val colors = Theme.colorScheme
    val isActionKey = key !is CopticKeyboardKey.Character &&
        key !is CopticKeyboardKey.Diacritic &&
        key !is CopticKeyboardKey.Space
    val isHighlighted = (key is CopticKeyboardKey.Shift && isShiftActive) ||
        key is CopticKeyboardKey.Done ||
        key is CopticKeyboardKey.Enter

    val weight = when (key) {
        is CopticKeyboardKey.Character -> key.weight
        CopticKeyboardKey.Space -> 4.2f
        CopticKeyboardKey.Shift, CopticKeyboardKey.Backspace -> 1.4f
        CopticKeyboardKey.ModeSwitch -> 1.2f
        CopticKeyboardKey.Done, CopticKeyboardKey.Enter -> 1.3f
        CopticKeyboardKey.SystemKeyboard -> 1.1f
        is CopticKeyboardKey.Diacritic -> 1f
    }

    val backgroundColor = when {
        isHighlighted -> colors.primary
        isActionKey -> colors.surface.copy(alpha = 0.72f)
        else -> colors.surface
    }

    val borderColor = when {
        isHighlighted -> colors.primary
        isActionKey -> colors.outline.copy(alpha = 0.45f)
        else -> colors.outlineVariant
    }

    val contentColor = when {
        isHighlighted -> colors.onPrimary
        else -> colors.onBackground
    }

    val currentOnClick by rememberUpdatedState(onClick)
    val backspaceInteractionSource = remember { MutableInteractionSource() }

    val interactionModifier = if (key is CopticKeyboardKey.Backspace) {
        Modifier
            .indication(backspaceInteractionSource, LocalIndication.current)
            .semantics {
                role = Role.Button
                contentDescription = "\u232B"
                onClick {
                    currentOnClick()
                    true
                }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val press = PressInteraction.Press(down.position)
                        backspaceInteractionSource.tryEmit(press)
                        currentOnClick()
                        val repeatJob = launch {
                            delay(BACKSPACE_INITIAL_DELAY_MS)
                            val startTime = TimeSource.Monotonic.markNow()
                            while (true) {
                                currentOnClick()
                                val interval = if (startTime.elapsedNow() >= BACKSPACE_ACCELERATION_THRESHOLD) {
                                    BACKSPACE_FAST_INTERVAL_MS
                                } else {
                                    BACKSPACE_REPEAT_INTERVAL_MS
                                }
                                delay(interval)
                            }
                        }
                        val up = waitForUpOrCancellation()
                        repeatJob.cancel()
                        backspaceInteractionSource.tryEmit(
                            if (up != null) PressInteraction.Release(press) else PressInteraction.Cancel(press)
                        )
                    }
                }
            }
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .weight(weight)
            .height(42.dp)
            .clip(KeyShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = KeyShape)
            .then(interactionModifier)
            .padding(horizontal = 4.dp)
    ) {
        if (key is CopticKeyboardKey.SystemKeyboard) {
            Icon(
                painter = painterResource(Res.drawable.ic_globe),
                contentDescription = stringResource(Res.string.coptic_keyboard_switch_system_label),
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        } else {
            val label = when (key) {
                is CopticKeyboardKey.Character -> if (isShiftActive) key.upper else key.lower
                is CopticKeyboardKey.Diacritic -> key.displayLabel
                CopticKeyboardKey.Shift -> if (isShiftActive) "\u21EA" else "\u21E7"
                CopticKeyboardKey.Backspace -> "\u232B"
                CopticKeyboardKey.Space -> stringResource(Res.string.coptic_keyboard_spacebar_label)
                CopticKeyboardKey.ModeSwitch -> if (isNumericMode) "\u2C80\u2C82" else "123"
                CopticKeyboardKey.Enter -> "\u21B5"
                CopticKeyboardKey.Done -> stringResource(Res.string.coptic_keyboard_done_label)
                CopticKeyboardKey.SystemKeyboard -> ""
            }

            val textStyle = when (key) {
                is CopticKeyboardKey.Character, is CopticKeyboardKey.Diacritic -> copticKeyTextStyle
                CopticKeyboardKey.Shift, CopticKeyboardKey.Backspace -> actionIconTextStyle
                CopticKeyboardKey.Enter -> enterIconTextStyle
                CopticKeyboardKey.ModeSwitch -> {
                    if (isNumericMode) modeCopticTextStyle else Theme.typography.labelMedium
                }

                else -> Theme.typography.labelMedium
            }

            Text(
                text = label,
                style = textStyle,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun CopticKeyboardPreview() {
    Theme {
        CopticKeyboard(
            onCharacterInput = {},
            onBackspace = {},
            onSwitchToSystemKeyboard = {},
            onDone = {}
        )
    }
}
