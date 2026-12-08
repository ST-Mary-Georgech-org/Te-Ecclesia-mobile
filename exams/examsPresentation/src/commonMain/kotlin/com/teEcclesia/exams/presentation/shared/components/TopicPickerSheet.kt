package com.teEcclesia.exams.presentation.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionTopic
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.manage_topics
import teecclesia.designsystem.generated.resources.topics

@Composable
fun TopicPickerSheet(
    isVisible: Boolean,
    title: String,
    topics: List<QuestionTopic>,
    selectedTopic: QuestionTopic?,
    nullOptionLabel: String,
    onSelectTopic: (QuestionTopic?) -> Unit,
    onDismiss: () -> Unit,
    onManageTopicsClick: (() -> Unit)? = null
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        TopicPickerSheetContent(
            title = title,
            topics = topics,
            selectedTopic = selectedTopic,
            nullOptionLabel = nullOptionLabel,
            onSelectTopic = onSelectTopic,
            onManageTopicsClick = onManageTopicsClick
        )
    }
}

@Composable
fun TopicPickerSheetContent(
    title: String,
    topics: List<QuestionTopic>,
    selectedTopic: QuestionTopic?,
    nullOptionLabel: String,
    onSelectTopic: (QuestionTopic?) -> Unit,
    onManageTopicsClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = Theme.typography.titleLarge,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            if (onManageTopicsClick != null) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.manage_topics),
                    onClick = onManageTopicsClick
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "null_topic") {
                TopicPickerRow(
                    name = nullOptionLabel,
                    isSelected = selectedTopic == null,
                    onClick = { onSelectTopic(null) }
                )
            }

            items(
                items = topics,
                key = { it.id }
            ) { topic ->
                TopicPickerRow(
                    name = topic.name,
                    isSelected = selectedTopic?.id == topic.id,
                    onClick = { onSelectTopic(topic) }
                )
            }
        }
    }
}

@Composable
private fun TopicPickerRow(
    name: String,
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
            text = name,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview
@Composable
private fun TopicPickerSheetPreview() {
    Theme {
        TopicPickerSheetContent(
            title = stringResource(Res.string.topics),
            topics = listOf(
                QuestionTopic(id = 1L, levelId = 1L, name = "طقس", lessons = emptyList()),
                QuestionTopic(id = 2L, levelId = 1L, name = "ألحان", lessons = emptyList())
            ),
            selectedTopic = QuestionTopic(id = 1L, levelId = 1L, name = "طقس", lessons = emptyList()),
            nullOptionLabel = "كل المواضيع",
            onSelectTopic = {},
            onManageTopicsClick = {}
        )
    }
}
