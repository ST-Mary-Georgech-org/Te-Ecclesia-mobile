package com.teEcclesia.exams.presentation.screen.takeExam.components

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
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.TakeExamOption
import com.teEcclesia.exams.presentation.shared.components.QuestionImagePreview
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.multi_select_hint

@Composable
fun McqAnswerInput(
    options: List<TakeExamOption>,
    selectedOptionIds: List<Long>,
    isMultiSelect: Boolean,
    onSelectOption: (Long) -> Unit,
    onClickZoomImage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isMultiSelect) {
            Text(
                text = stringResource(Res.string.multi_select_hint),
                style = Theme.typography.labelMedium,
                color = Theme.colorScheme.primary
            )
        }

        options.forEach { option ->
            val isSelected = option.id in selectedOptionIds
            val bgColor = if (isSelected) {
                Theme.colorScheme.surfaceVariant
            } else {
                Theme.colorScheme.background
            }
            val borderColor = if (isSelected) {
                Theme.colorScheme.primary
            } else {
                Theme.colorScheme.outlineVariant
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickableNoRipple { onSelectOption(option.id) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isMultiSelect) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onSelectOption(option.id) }
                        )
                    } else {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectOption(option.id) }
                        )
                    }
                    Text(
                        text = option.optionText,
                        style = Theme.typography.bodyLarge,
                        color = Theme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                }

                val optImageUrl = option.imageUrl
                if (!optImageUrl.isNullOrBlank()) {
                    QuestionImagePreview(
                        imageUrl = optImageUrl,
                        onClickZoom = { onClickZoomImage(optImageUrl) },
                        onClickRemove = null
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun McqAnswerInputPreview() {
    Theme {
        McqAnswerInput(
            options = listOf(
                TakeExamOption(id = 1L, optionText = "البابا كيرلس السادس", imageUrl = null),
                TakeExamOption(id = 2L, optionText = "البابا شنودة الثالث", imageUrl = null)
            ),
            selectedOptionIds = listOf(1L),
            isMultiSelect = false,
            onSelectOption = {},
            onClickZoomImage = {}
        )
    }
}
