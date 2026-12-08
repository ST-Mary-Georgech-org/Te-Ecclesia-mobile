package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.answer_false
import teecclesia.designsystem.generated.resources.answer_true

@Composable
fun TrueFalseAnswerInput(
    selectedBoolean: Boolean?,
    onSelectBoolean: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BooleanAnswerButton(
            label = stringResource(Res.string.answer_true),
            isSelected = selectedBoolean == true,
            onClick = { onSelectBoolean(true) },
            modifier = Modifier.weight(1f)
        )
        BooleanAnswerButton(
            label = stringResource(Res.string.answer_false),
            isSelected = selectedBoolean == false,
            onClick = { onSelectBoolean(false) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BooleanAnswerButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) Theme.colorScheme.surfaceVariant else Theme.colorScheme.background
    val borderColor = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickableNoRipple(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
        Text(
            text = label,
            style = Theme.typography.titleSmall,
            color = Theme.colorScheme.onBackground
        )
    }
}

@Preview
@Composable
private fun TrueFalseAnswerInputPreview() {
    Theme {
        TrueFalseAnswerInput(
            selectedBoolean = true,
            onSelectBoolean = {}
        )
    }
}
