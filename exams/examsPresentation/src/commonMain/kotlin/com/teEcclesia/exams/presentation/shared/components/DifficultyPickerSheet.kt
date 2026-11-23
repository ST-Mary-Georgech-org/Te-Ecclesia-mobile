package com.teEcclesia.exams.presentation.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_difficulties
import teecclesia.designsystem.generated.resources.difficulty

@Composable
fun DifficultyPickerSheet(
    isVisible: Boolean,
    selectedDifficulty: QuestionDifficulty?,
    includeAllOption: Boolean,
    onSelectDifficulty: (QuestionDifficulty?) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        DifficultyPickerSheetContent(
            selectedDifficulty = selectedDifficulty,
            includeAllOption = includeAllOption,
            onSelectDifficulty = onSelectDifficulty
        )
    }
}

@Composable
fun DifficultyPickerSheetContent(
    selectedDifficulty: QuestionDifficulty?,
    includeAllOption: Boolean,
    onSelectDifficulty: (QuestionDifficulty?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.difficulty),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        if (includeAllOption) {
            DifficultyOptionRow(
                label = stringResource(Res.string.all_difficulties),
                isSelected = selectedDifficulty == null,
                onClick = { onSelectDifficulty(null) }
            )
        }

        QuestionDifficulty.entries.forEach { diff ->
            DifficultyOptionRow(
                label = stringResource(diff.toLabelResource()),
                isSelected = selectedDifficulty == diff,
                onClick = { onSelectDifficulty(diff) }
            )
        }
    }
}

@Composable
private fun DifficultyOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) Theme.colorScheme.surfaceVariant else Theme.colorScheme.surface
    val borderColor = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickableNoRipple(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
        Text(
            text = label,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground
        )
    }
}

@Preview
@Composable
private fun DifficultyPickerSheetPreview() {
    Theme {
        DifficultyPickerSheetContent(
            selectedDifficulty = QuestionDifficulty.MEDIUM,
            includeAllOption = true,
            onSelectDifficulty = {}
        )
    }
}
