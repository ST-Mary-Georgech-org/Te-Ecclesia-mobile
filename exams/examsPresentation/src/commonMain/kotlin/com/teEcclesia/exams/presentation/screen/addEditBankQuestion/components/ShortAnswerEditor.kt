package com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.BankAcceptedAnswerDraft
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.accepted_answers_label
import teecclesia.designsystem.generated.resources.auto_grade_toggle

@Composable
fun ShortAnswerEditor(
    isAutoGraded: Boolean,
    normalizeArabic: Boolean,
    caseSensitive: Boolean,
    acceptedAnswers: List<BankAcceptedAnswerDraft>,
    onIsAutoGradedChange: (Boolean) -> Unit,
    onNormalizeArabicChange: (Boolean) -> Unit,
    onCaseSensitiveChange: (Boolean) -> Unit,
    onAnswerTextChange: (Int, String) -> Unit,
    onAddAnswer: () -> Unit,
    onDeleteAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LabeledToggleRow(
            label = stringResource(Res.string.auto_grade_toggle),
            checked = isAutoGraded,
            onCheckedChange = onIsAutoGradedChange
        )

        if (isAutoGraded) {
            AcceptedAnswersListSection(
                title = stringResource(Res.string.accepted_answers_label),
                answers = acceptedAnswers,
                onAnswerTextChange = onAnswerTextChange,
                onAddAnswer = onAddAnswer,
                onDeleteAnswer = onDeleteAnswer
            )
            TextNormalizationSettingsSection(
                normalizeArabic = normalizeArabic,
                caseSensitive = caseSensitive,
                onNormalizeArabicChange = onNormalizeArabicChange,
                onCaseSensitiveChange = onCaseSensitiveChange
            )
        }
    }
}

@Preview
@Composable
private fun ShortAnswerEditorPreview() {
    Theme {
        ShortAnswerEditor(
            isAutoGraded = true,
            normalizeArabic = true,
            caseSensitive = false,
            acceptedAnswers = listOf(
                BankAcceptedAnswerDraft(localId = 1, blankIndex = 1, text = "إبراهيم")
            ),
            onIsAutoGradedChange = {},
            onNormalizeArabicChange = {},
            onCaseSensitiveChange = {},
            onAnswerTextChange = { _, _ -> },
            onAddAnswer = {},
            onDeleteAnswer = {}
        )
    }
}
