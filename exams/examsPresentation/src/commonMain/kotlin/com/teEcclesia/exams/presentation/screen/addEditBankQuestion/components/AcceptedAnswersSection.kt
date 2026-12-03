package com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components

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
import com.teEcclesia.exams.presentation.shared.components.copticFocusTarget
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankAcceptedAnswerDraft
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankQuestionCopticTarget
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.accepted_answer_hint
import teecclesia.designsystem.generated.resources.add_accepted_answer
import teecclesia.designsystem.generated.resources.case_sensitive_label
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.ic_plus
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.normalize_arabic_label
import teecclesia.designsystem.generated.resources.normalize_coptic_diacritics_label

@Composable
fun AcceptedAnswersListSection(
    title: String,
    answers: List<BankAcceptedAnswerDraft>,
    isCopticKeyboardEnabled: Boolean,
    activeCopticTarget: BankQuestionCopticTarget?,
    onAnswerTextChange: (Int, String) -> Unit,
    onFocusAnswer: (Int) -> Unit,
    onAddAnswer: () -> Unit,
    onDeleteAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = Theme.typography.titleSmall,
            color = Theme.colorScheme.onBackground
        )

        answers.forEach { draft ->
            key(draft.localId) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = draft.text,
                        onValueChange = { onAnswerTextChange(draft.localId, it) },
                        labelText = stringResource(Res.string.accepted_answer_hint),
                        modifier = Modifier
                            .weight(1f)
                            .copticFocusTarget(
                                isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                                isActiveTarget = activeCopticTarget == BankQuestionCopticTarget.AcceptedAnswer(draft.localId),
                                onFocused = { onFocusAnswer(draft.localId) }
                            )
                    )
                    if (answers.size > 1) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_trash),
                            contentDescription = stringResource(Res.string.delete),
                            tint = Theme.colorScheme.error,
                            modifier = Modifier
                                .size(20.dp)
                                .clickableNoRipple { onDeleteAnswer(draft.localId) }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickableNoRipple(onClick = onAddAnswer)
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_plus),
                contentDescription = null,
                tint = Theme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(Res.string.add_accepted_answer),
                style = Theme.typography.labelLarge,
                color = Theme.colorScheme.primary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
fun TextNormalizationSettingsSection(
    normalizeArabic: Boolean,
    normalizeCopticDiacritics: Boolean,
    caseSensitive: Boolean,
    onNormalizeArabicChange: (Boolean) -> Unit,
    onNormalizeCopticDiacriticsChange: (Boolean) -> Unit,
    onCaseSensitiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LabeledToggleRow(
            label = stringResource(Res.string.normalize_arabic_label),
            checked = normalizeArabic,
            onCheckedChange = onNormalizeArabicChange
        )
        LabeledToggleRow(
            label = stringResource(Res.string.normalize_coptic_diacritics_label),
            checked = normalizeCopticDiacritics,
            onCheckedChange = onNormalizeCopticDiacriticsChange
        )
        LabeledToggleRow(
            label = stringResource(Res.string.case_sensitive_label),
            checked = caseSensitive,
            onCheckedChange = onCaseSensitiveChange
        )
    }
}

@Preview
@Composable
private fun AcceptedAnswersSectionPreview() {
    Theme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AcceptedAnswersListSection(
                title = "الإجابات المقبولة",
                answers = listOf(
                    BankAcceptedAnswerDraft(localId = 1, blankIndex = 1, text = "إبراهيم"),
                    BankAcceptedAnswerDraft(localId = 2, blankIndex = 1, text = "أبرام")
                ),
                isCopticKeyboardEnabled = false,
                activeCopticTarget = null,
                onAnswerTextChange = { _, _ -> },
                onFocusAnswer = {},
                onAddAnswer = {},
                onDeleteAnswer = {}
            )
            TextNormalizationSettingsSection(
                normalizeArabic = true,
                normalizeCopticDiacritics = true,
                caseSensitive = false,
                onNormalizeArabicChange = {},
                onNormalizeCopticDiacriticsChange = {},
                onCaseSensitiveChange = {}
            )
        }
    }
}
