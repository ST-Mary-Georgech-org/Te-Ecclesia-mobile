package com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankOptionDraft
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankQuestionCopticTarget
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.components.copticFocusTarget
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_option
import teecclesia.designsystem.generated.resources.allow_partial_credit_label
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_plus
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.option_hint
import teecclesia.designsystem.generated.resources.options_label
import teecclesia.designsystem.generated.resources.shuffle_options_label

@Composable
fun McqOptionsEditor(
    options: List<BankOptionDraft>,
    isMultiSelect: Boolean,
    shuffleOptions: Boolean,
    allowPartialCredit: Boolean,
    isCopticKeyboardEnabled: Boolean,
    activeCopticTarget: BankQuestionCopticTarget?,
    onOptionTextChange: (Int, String) -> Unit,
    onFocusOption: (Int) -> Unit,
    onToggleCorrect: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onDeleteOption: (Int) -> Unit,
    onAddOption: () -> Unit,
    onShuffleOptionsChange: (Boolean) -> Unit,
    onAllowPartialCreditChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.options_label),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        options.forEachIndexed { index, option ->
            key(option.localId) {
                Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = if (option.isCorrect) {
                            Theme.colorScheme.primary
                        } else {
                            Theme.colorScheme.outlineVariant
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isMultiSelect) {
                        Checkbox(
                            checked = option.isCorrect,
                            onCheckedChange = { onToggleCorrect(option.localId) }
                        )
                    } else {
                        RadioButton(
                            selected = option.isCorrect,
                            onClick = { onToggleCorrect(option.localId) }
                        )
                    }

                    CustomTextField(
                        value = option.text,
                        onValueChange = { onOptionTextChange(option.localId, it) },
                        labelText = stringResource(Res.string.option_hint, index + 1),
                        modifier = Modifier
                            .weight(1f)
                            .copticFocusTarget(
                                isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                                isActiveTarget = activeCopticTarget == BankQuestionCopticTarget.OptionText(option.localId),
                                onFocused = { onFocusOption(option.localId) }
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (index > 0) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_down),
                            contentDescription = null,
                            tint = Theme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(18.dp)
                                .graphicsLayer { rotationZ = 180f }
                                .clickableNoRipple { onMoveUp(option.localId) }
                        )
                    }
                    if (index < options.lastIndex) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_down),
                            contentDescription = null,
                            tint = Theme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(18.dp)
                                .clickableNoRipple { onMoveDown(option.localId) }
                        )
                    }
                    if (options.size > 2) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_trash),
                            contentDescription = stringResource(Res.string.delete),
                            tint = Theme.colorScheme.error,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(18.dp)
                                .clickableNoRipple { onDeleteOption(option.localId) }
                        )
                    }
                }
            }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickableNoRipple(onClick = onAddOption)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_plus),
                contentDescription = null,
                tint = Theme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(Res.string.add_option),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }

        LabeledToggleRow(
            label = stringResource(Res.string.shuffle_options_label),
            checked = shuffleOptions,
            onCheckedChange = onShuffleOptionsChange
        )

        if (isMultiSelect) {
            LabeledToggleRow(
                label = stringResource(Res.string.allow_partial_credit_label),
                checked = allowPartialCredit,
                onCheckedChange = onAllowPartialCreditChange
            )
        }
    }
}

@Preview
@Composable
private fun McqOptionsEditorPreview() {
    Theme {
        McqOptionsEditor(
            options = listOf(
                BankOptionDraft(localId = 1, text = "أبونا بيشوي", matchText = "", isCorrect = true),
                BankOptionDraft(localId = 2, text = "أبونا متى", matchText = "", isCorrect = false)
            ),
            isMultiSelect = false,
            shuffleOptions = true,
            allowPartialCredit = false,
            isCopticKeyboardEnabled = false,
            activeCopticTarget = null,
            onOptionTextChange = { _, _ -> },
            onFocusOption = {},
            onToggleCorrect = {},
            onMoveUp = {},
            onMoveDown = {},
            onDeleteOption = {},
            onAddOption = {},
            onShuffleOptionsChange = {},
            onAllowPartialCreditChange = {}
        )
    }
}
