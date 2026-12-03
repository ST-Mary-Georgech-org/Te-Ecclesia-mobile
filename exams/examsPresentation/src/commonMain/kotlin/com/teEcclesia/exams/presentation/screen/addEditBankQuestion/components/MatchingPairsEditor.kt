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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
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
import teecclesia.designsystem.generated.resources.add_pair
import teecclesia.designsystem.generated.resources.allow_partial_credit_label
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.ic_plus
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.matching_left_hint
import teecclesia.designsystem.generated.resources.matching_pairs_label
import teecclesia.designsystem.generated.resources.matching_right_hint

@Composable
fun MatchingPairsEditor(
    pairs: List<BankOptionDraft>,
    allowPartialCredit: Boolean,
    isCopticKeyboardEnabled: Boolean,
    activeCopticTarget: BankQuestionCopticTarget?,
    onLeftTextChange: (Int, String) -> Unit,
    onRightTextChange: (Int, String) -> Unit,
    onFocusLeft: (Int) -> Unit,
    onFocusRight: (Int) -> Unit,
    onDeletePair: (Int) -> Unit,
    onAddPair: () -> Unit,
    onAllowPartialCreditChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.matching_pairs_label),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        pairs.forEachIndexed { index, pair ->
            key(pair.localId) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Theme.colorScheme.surface)
                        .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${index + 1}",
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.primary
                        )
                        if (pairs.size > 2) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_trash),
                                contentDescription = stringResource(Res.string.delete),
                                tint = Theme.colorScheme.error,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickableNoRipple { onDeletePair(pair.localId) }
                            )
                        }
                    }

                    CustomTextField(
                        value = pair.text,
                        onValueChange = { onLeftTextChange(pair.localId, it) },
                        labelText = stringResource(Res.string.matching_left_hint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .copticFocusTarget(
                                isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                                isActiveTarget = activeCopticTarget == BankQuestionCopticTarget.OptionText(pair.localId),
                                onFocused = { onFocusLeft(pair.localId) }
                            )
                    )
                    CustomTextField(
                        value = pair.matchText,
                        onValueChange = { onRightTextChange(pair.localId, it) },
                        labelText = stringResource(Res.string.matching_right_hint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .copticFocusTarget(
                                isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                                isActiveTarget = activeCopticTarget == BankQuestionCopticTarget.OptionMatchText(pair.localId),
                                onFocused = { onFocusRight(pair.localId) }
                            )
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickableNoRipple(onClick = onAddPair)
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
                text = stringResource(Res.string.add_pair),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }

        LabeledToggleRow(
            label = stringResource(Res.string.allow_partial_credit_label),
            checked = allowPartialCredit,
            onCheckedChange = onAllowPartialCreditChange
        )
    }
}

@Preview
@Composable
private fun MatchingPairsEditorPreview() {
    Theme {
        MatchingPairsEditor(
            pairs = listOf(
                BankOptionDraft(localId = 1, text = "القداس الباسيلي", matchText = "للأيام العادية", isCorrect = false),
                BankOptionDraft(localId = 2, text = "القداس الغريغوري", matchText = "للأعياد", isCorrect = false)
            ),
            allowPartialCredit = true,
            isCopticKeyboardEnabled = false,
            activeCopticTarget = null,
            onLeftTextChange = { _, _ -> },
            onRightTextChange = { _, _ -> },
            onFocusLeft = {},
            onFocusRight = {},
            onDeletePair = {},
            onAddPair = {},
            onAllowPartialCreditChange = {}
        )
    }
}
