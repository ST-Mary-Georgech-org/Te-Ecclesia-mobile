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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankOptionDraft
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_item
import teecclesia.designsystem.generated.resources.allow_partial_credit_label
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_plus
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.ordering_item_hint
import teecclesia.designsystem.generated.resources.ordering_items_label

@Composable
fun OrderingItemsEditor(
    items: List<BankOptionDraft>,
    allowPartialCredit: Boolean,
    onItemTextChange: (Int, String) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onDeleteItem: (Int) -> Unit,
    onAddItem: () -> Unit,
    onAllowPartialCreditChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.ordering_items_label),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.surface)
                    .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CustomTextField(
                    value = item.text,
                    onValueChange = { onItemTextChange(item.localId, it) },
                    labelText = stringResource(Res.string.ordering_item_hint, index + 1),
                    modifier = Modifier.weight(1f)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (index > 0) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_down),
                            contentDescription = null,
                            tint = Theme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = 180f }
                                .clickableNoRipple { onMoveUp(item.localId) }
                        )
                    }
                    if (index < items.lastIndex) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_down),
                            contentDescription = null,
                            tint = Theme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickableNoRipple { onMoveDown(item.localId) }
                        )
                    }
                }

                if (items.size > 2) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_trash),
                        contentDescription = stringResource(Res.string.delete),
                        tint = Theme.colorScheme.error,
                        modifier = Modifier
                            .size(18.dp)
                            .clickableNoRipple { onDeleteItem(item.localId) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickableNoRipple(onClick = onAddItem)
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
                text = stringResource(Res.string.add_item),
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
private fun OrderingItemsEditorPreview() {
    Theme {
        OrderingItemsEditor(
            items = listOf(
                BankOptionDraft(localId = 1, text = "صلاة باكر", matchText = "", isCorrect = false),
                BankOptionDraft(localId = 2, text = "تقديم الحمل", matchText = "", isCorrect = false)
            ),
            allowPartialCredit = true,
            onItemTextChange = { _, _ -> },
            onMoveUp = {},
            onMoveDown = {},
            onDeleteItem = {},
            onAddItem = {},
            onAllowPartialCreditChange = {}
        )
    }
}
