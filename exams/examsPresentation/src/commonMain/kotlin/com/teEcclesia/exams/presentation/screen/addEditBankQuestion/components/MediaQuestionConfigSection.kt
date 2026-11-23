package com.teEcclesia.exams.presentation.screen.addEditBankQuestion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.presentation.screen.addEditBankQuestion.AllowedFileTypeOption
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.allowed_file_types_label
import teecclesia.designsystem.generated.resources.audio_adults_only_notice
import teecclesia.designsystem.generated.resources.duration_minutes
import teecclesia.designsystem.generated.resources.max_audio_duration_label

private val AUDIO_DURATION_MINUTES = listOf(1, 2, 3, 5)
private const val SECONDS_PER_MINUTE = 60

@Composable
fun FileUploadConfigSection(
    selectedOption: AllowedFileTypeOption,
    onSelectOption: (AllowedFileTypeOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.allowed_file_types_label),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AllowedFileTypeOption.entries.forEach { option ->
                FilterChip(
                    selected = selectedOption == option,
                    onClick = { onSelectOption(option) },
                    label = {
                        Text(
                            text = stringResource(option.toLabelResource()),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun AudioRecordingConfigSection(
    maxDurationSeconds: Int,
    onSelectDurationSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.max_audio_duration_label),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AUDIO_DURATION_MINUTES.forEach { minutes ->
                val seconds = minutes * SECONDS_PER_MINUTE
                FilterChip(
                    selected = maxDurationSeconds == seconds,
                    onClick = { onSelectDurationSeconds(seconds) },
                    label = {
                        Text(
                            text = stringResource(Res.string.duration_minutes, minutes),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Theme.colorScheme.tertiary.copy(alpha = 0.1f))
                .border(
                    width = 1.dp,
                    color = Theme.colorScheme.tertiary.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(12.dp)
        ) {
            Text(
                text = stringResource(Res.string.audio_adults_only_notice),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.tertiary
            )
        }
    }
}

@Preview
@Composable
private fun MediaQuestionConfigSectionPreview() {
    Theme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FileUploadConfigSection(
                selectedOption = AllowedFileTypeOption.ANY,
                onSelectOption = {}
            )
            AudioRecordingConfigSection(
                maxDurationSeconds = 120,
                onSelectDurationSeconds = {}
            )
        }
    }
}
