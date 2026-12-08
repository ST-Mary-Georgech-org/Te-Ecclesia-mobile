package com.teEcclesia.exams.presentation.screen.addExam.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.select_date
import teecclesia.designsystem.generated.resources.select_time

@Composable
fun ExamDateTimePickerSection(
    title: String,
    selectedDate: LocalDate?,
    selectedTime: LocalTime?,
    onClickDate: () -> Unit,
    onClickTime: () -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                text = selectedDate?.format() ?: stringResource(Res.string.select_date),
                onClick = onClickDate,
                modifier = Modifier.weight(1f)
            )

            AppButton(
                type = AppButtonType.Secondary,
                text = selectedTime?.format() ?: stringResource(Res.string.select_time),
                onClick = onClickTime,
                modifier = Modifier.weight(1f)
            )
        }

        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.error
            )
        }
    }
}

@Preview
@Composable
private fun ExamDateTimePickerSectionPreview() {
    Theme {
        ExamDateTimePickerSection(
            title = "تاريخ ووقت البدء",
            selectedDate = LocalDate(2026, 11, 18),
            selectedTime = LocalTime(10, 0),
            onClickDate = {},
            onClickTime = {},
            errorText = null
        )
    }
}
