package com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankAcceptedAnswerDraft
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankQuestionCopticTarget
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.allow_partial_credit_label
import teecclesia.designsystem.generated.resources.auto_grade_toggle
import teecclesia.designsystem.generated.resources.blank_number_label
import teecclesia.designsystem.generated.resources.insert_blank

@Composable
fun FillInTheBlankEditor(
    blankIndices: List<Int>,
    isAutoGraded: Boolean,
    allowPartialCredit: Boolean,
    normalizeArabic: Boolean,
    normalizeCopticDiacritics: Boolean,
    caseSensitive: Boolean,
    acceptedAnswers: List<BankAcceptedAnswerDraft>,
    isCopticKeyboardEnabled: Boolean,
    activeCopticTarget: BankQuestionCopticTarget?,
    onInsertBlank: () -> Unit,
    onIsAutoGradedChange: (Boolean) -> Unit,
    onAllowPartialCreditChange: (Boolean) -> Unit,
    onNormalizeArabicChange: (Boolean) -> Unit,
    onNormalizeCopticDiacriticsChange: (Boolean) -> Unit,
    onCaseSensitiveChange: (Boolean) -> Unit,
    onAnswerTextChange: (Int, String) -> Unit,
    onFocusAnswer: (Int) -> Unit,
    onAddAnswerForBlank: (Int) -> Unit,
    onDeleteAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppButton(
            type = AppButtonType.Secondary,
            size = AppButtonSize.Small,
            text = stringResource(Res.string.insert_blank),
            onClick = onInsertBlank
        )

        LabeledToggleRow(
            label = stringResource(Res.string.auto_grade_toggle),
            checked = isAutoGraded,
            onCheckedChange = onIsAutoGradedChange
        )

        if (isAutoGraded) {
            blankIndices.forEach { blankIndex ->
                val answersForBlank = acceptedAnswers.filter { it.blankIndex == blankIndex }
                AcceptedAnswersListSection(
                    title = stringResource(Res.string.blank_number_label, blankIndex),
                    answers = answersForBlank,
                    isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                    activeCopticTarget = activeCopticTarget,
                    onAnswerTextChange = onAnswerTextChange,
                    onFocusAnswer = onFocusAnswer,
                    onAddAnswer = { onAddAnswerForBlank(blankIndex) },
                    onDeleteAnswer = onDeleteAnswer
                )
            }

            if (blankIndices.size > 1) {
                LabeledToggleRow(
                    label = stringResource(Res.string.allow_partial_credit_label),
                    checked = allowPartialCredit,
                    onCheckedChange = onAllowPartialCreditChange
                )
            }

            TextNormalizationSettingsSection(
                normalizeArabic = normalizeArabic,
                normalizeCopticDiacritics = normalizeCopticDiacritics,
                caseSensitive = caseSensitive,
                onNormalizeArabicChange = onNormalizeArabicChange,
                onNormalizeCopticDiacriticsChange = onNormalizeCopticDiacriticsChange,
                onCaseSensitiveChange = onCaseSensitiveChange
            )
        }
    }
}

@Preview
@Composable
private fun FillInTheBlankEditorPreview() {
    Theme {
        FillInTheBlankEditor(
            blankIndices = listOf(1, 2),
            isAutoGraded = true,
            allowPartialCredit = true,
            normalizeArabic = true,
            normalizeCopticDiacritics = true,
            caseSensitive = false,
            acceptedAnswers = listOf(
                BankAcceptedAnswerDraft(localId = 1, blankIndex = 1, text = "بطرس"),
                BankAcceptedAnswerDraft(localId = 2, blankIndex = 2, text = "بولس")
            ),
            isCopticKeyboardEnabled = false,
            activeCopticTarget = null,
            onInsertBlank = {},
            onIsAutoGradedChange = {},
            onAllowPartialCreditChange = {},
            onNormalizeArabicChange = {},
            onNormalizeCopticDiacriticsChange = {},
            onCaseSensitiveChange = {},
            onAnswerTextChange = { _, _ -> },
            onFocusAnswer = {},
            onAddAnswerForBlank = {},
            onDeleteAnswer = {}
        )
    }
}
