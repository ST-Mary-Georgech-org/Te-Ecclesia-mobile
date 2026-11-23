package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.blank_number_label

private val DISPLAY_BLANK_REGEX = Regex("""\{\{(\d+)\}\}""")

@Composable
fun FillBlankAnswerInput(
    questionText: String,
    blankIndices: List<Int>,
    blankAnswers: Map<Int, String>,
    onBlankAnswerChange: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedText = DISPLAY_BLANK_REGEX.replace(questionText) { match ->
        "(${match.groupValues[1]}) _____"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = formattedText,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground
        )

        blankIndices.forEach { blankIndex ->
            CustomTextField(
                value = blankAnswers[blankIndex].orEmpty(),
                onValueChange = { onBlankAnswerChange(blankIndex, it) },
                labelText = stringResource(Res.string.blank_number_label, blankIndex),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun FillBlankAnswerInputPreview() {
    Theme {
        FillBlankAnswerInput(
            questionText = "تُصلّى صلاة {{1}} قبل تقديم {{2}}",
            blankIndices = listOf(1, 2),
            blankAnswers = mapOf(1 to "باكر"),
            onBlankAnswerChange = { _, _ -> }
        )
    }
}
