package com.teEcclesia.exams.presentation.screen.manageTopics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_lesson
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.confirm
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.edit_lesson
import teecclesia.designsystem.generated.resources.edit_topic
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_edit
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.lesson_number_hint
import teecclesia.designsystem.generated.resources.lesson_title_optional_hint
import teecclesia.designsystem.generated.resources.lessons
import teecclesia.designsystem.generated.resources.lessons_count_badge
import teecclesia.designsystem.generated.resources.no_lessons_found
import teecclesia.designsystem.generated.resources.topic_name_hint

@Composable
fun ManageTopicCard(
    topic: QuestionTopic,
    isEditing: Boolean,
    editingTopicName: String,
    isSavingTopic: Boolean,
    isExpanded: Boolean,
    newLessonNumberText: String,
    newLessonTitle: String,
    editingLesson: QuestionTopicLesson?,
    editingLessonNumberText: String,
    editingLessonTitle: String,
    isSavingLesson: Boolean,
    onStartEditTopic: () -> Unit,
    onEditingTopicNameChange: (String) -> Unit,
    onCancelEditTopic: () -> Unit,
    onConfirmEditTopic: () -> Unit,
    onRequestDeleteTopic: () -> Unit,
    onToggleExpand: () -> Unit,
    onNewLessonNumberChange: (String) -> Unit,
    onNewLessonTitleChange: (String) -> Unit,
    onClickAddLesson: () -> Unit,
    onStartEditLesson: (QuestionTopicLesson) -> Unit,
    onEditingLessonNumberChange: (String) -> Unit,
    onEditingLessonTitleChange: (String) -> Unit,
    onCancelEditLesson: () -> Unit,
    onConfirmEditLesson: () -> Unit,
    onRequestDeleteLesson: (QuestionTopicLesson) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isEditing) {
            CustomTextField(
                value = editingTopicName,
                onValueChange = onEditingTopicNameChange,
                labelText = stringResource(Res.string.topic_name_hint),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.cancel),
                    onClick = onCancelEditTopic,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.confirm),
                    state = when {
                        isSavingTopic -> AppButtonState.Loading
                        editingTopicName.isBlank() -> AppButtonState.Disabled
                        else -> AppButtonState.Enabled
                    },
                    onClick = onConfirmEditTopic,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = topic.name,
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                ExamTagBadge(
                    text = stringResource(Res.string.lessons_count_badge, topic.lessons.size),
                    color = Theme.colorScheme.primary
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_edit),
                    contentDescription = stringResource(Res.string.edit_topic),
                    tint = Theme.colorScheme.primary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickableNoRipple(onClick = onStartEditTopic)
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_trash),
                    contentDescription = stringResource(Res.string.delete),
                    tint = Theme.colorScheme.error,
                    modifier = Modifier
                        .size(20.dp)
                        .clickableNoRipple(onClick = onRequestDeleteTopic)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Theme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .clickableNoRipple(onClick = onToggleExpand)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${stringResource(Res.string.lessons)} (${topic.lessons.size})",
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(Res.string.add_lesson),
                style = Theme.typography.labelMedium,
                color = Theme.colorScheme.primary
            )
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_down),
                contentDescription = null,
                tint = Theme.colorScheme.primary,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = if (isExpanded) 180f else 0f }
            )
        }

        if (isExpanded) {
            TopicLessonsSection(
                lessons = topic.lessons,
                newLessonNumberText = newLessonNumberText,
                newLessonTitle = newLessonTitle,
                editingLesson = editingLesson,
                editingLessonNumberText = editingLessonNumberText,
                editingLessonTitle = editingLessonTitle,
                isSavingLesson = isSavingLesson,
                onNewLessonNumberChange = onNewLessonNumberChange,
                onNewLessonTitleChange = onNewLessonTitleChange,
                onClickAddLesson = onClickAddLesson,
                onStartEditLesson = onStartEditLesson,
                onEditingLessonNumberChange = onEditingLessonNumberChange,
                onEditingLessonTitleChange = onEditingLessonTitleChange,
                onCancelEditLesson = onCancelEditLesson,
                onConfirmEditLesson = onConfirmEditLesson,
                onRequestDeleteLesson = onRequestDeleteLesson
            )
        }
    }
}

@Composable
private fun TopicLessonsSection(
    lessons: List<QuestionTopicLesson>,
    newLessonNumberText: String,
    newLessonTitle: String,
    editingLesson: QuestionTopicLesson?,
    editingLessonNumberText: String,
    editingLessonTitle: String,
    isSavingLesson: Boolean,
    onNewLessonNumberChange: (String) -> Unit,
    onNewLessonTitleChange: (String) -> Unit,
    onClickAddLesson: () -> Unit,
    onStartEditLesson: (QuestionTopicLesson) -> Unit,
    onEditingLessonNumberChange: (String) -> Unit,
    onEditingLessonTitleChange: (String) -> Unit,
    onCancelEditLesson: () -> Unit,
    onConfirmEditLesson: () -> Unit,
    onRequestDeleteLesson: (QuestionTopicLesson) -> Unit
) {
    val isAddEnabled = newLessonNumberText.toIntOrNull()?.let { it > 0 } == true

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Theme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CustomTextField(
                value = newLessonNumberText,
                onValueChange = onNewLessonNumberChange,
                labelText = stringResource(Res.string.lesson_number_hint),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.38f)
            )
            CustomTextField(
                value = newLessonTitle,
                onValueChange = onNewLessonTitleChange,
                labelText = stringResource(Res.string.lesson_title_optional_hint),
                modifier = Modifier.weight(0.62f)
            )
        }

        AppButton(
            type = AppButtonType.Secondary,
            size = AppButtonSize.Small,
            text = stringResource(Res.string.add_lesson),
            state = when {
                isSavingLesson -> AppButtonState.Loading
                !isAddEnabled -> AppButtonState.Disabled
                else -> AppButtonState.Enabled
            },
            onClick = onClickAddLesson,
            modifier = Modifier.fillMaxWidth()
        )

        if (lessons.isEmpty()) {
            Text(
                text = stringResource(Res.string.no_lessons_found),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            )
        } else {
            lessons.forEach { lesson ->
                LessonItemRow(
                    lesson = lesson,
                    isEditing = editingLesson?.id == lesson.id,
                    editingLessonNumberText = editingLessonNumberText,
                    editingLessonTitle = editingLessonTitle,
                    isSavingLesson = isSavingLesson,
                    onStartEdit = { onStartEditLesson(lesson) },
                    onEditingNumberChange = onEditingLessonNumberChange,
                    onEditingTitleChange = onEditingLessonTitleChange,
                    onCancelEdit = onCancelEditLesson,
                    onConfirmEdit = onConfirmEditLesson,
                    onRequestDelete = { onRequestDeleteLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun LessonItemRow(
    lesson: QuestionTopicLesson,
    isEditing: Boolean,
    editingLessonNumberText: String,
    editingLessonTitle: String,
    isSavingLesson: Boolean,
    onStartEdit: () -> Unit,
    onEditingNumberChange: (String) -> Unit,
    onEditingTitleChange: (String) -> Unit,
    onCancelEdit: () -> Unit,
    onConfirmEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val isSaveEnabled = editingLessonNumberText.toIntOrNull()?.let { it > 0 } == true

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = editingLessonNumberText,
                    onValueChange = onEditingNumberChange,
                    labelText = stringResource(Res.string.lesson_number_hint),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.38f)
                )
                CustomTextField(
                    value = editingLessonTitle,
                    onValueChange = onEditingTitleChange,
                    labelText = stringResource(Res.string.lesson_title_optional_hint),
                    modifier = Modifier.weight(0.62f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.cancel),
                    onClick = onCancelEdit,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.confirm),
                    state = when {
                        isSavingLesson -> AppButtonState.Loading
                        !isSaveEnabled -> AppButtonState.Disabled
                        else -> AppButtonState.Enabled
                    },
                    onClick = onConfirmEdit,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formatLessonLabel(lesson.lessonNumber, lesson.title),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_edit),
                    contentDescription = stringResource(Res.string.edit_lesson),
                    tint = Theme.colorScheme.primary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickableNoRipple(onClick = onStartEdit)
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_trash),
                    contentDescription = stringResource(Res.string.delete),
                    tint = Theme.colorScheme.error,
                    modifier = Modifier
                        .size(18.dp)
                        .clickableNoRipple(onClick = onRequestDelete)
                )
            }
        }
    }
}

@Preview
@Composable
private fun ManageTopicCardPreview() {
    Theme {
        ManageTopicCard(
            topic = QuestionTopic(
                id = 1L,
                levelId = 1L,
                name = "طقس",
                lessons = listOf(
                    QuestionTopicLesson(id = 1L, topicId = 1L, lessonNumber = 1, title = "مقدمة في الطقس"),
                    QuestionTopicLesson(id = 2L, topicId = 1L, lessonNumber = 2, title = null)
                )
            ),
            isEditing = false,
            editingTopicName = "",
            isSavingTopic = false,
            isExpanded = true,
            newLessonNumberText = "3",
            newLessonTitle = "",
            editingLesson = null,
            editingLessonNumberText = "",
            editingLessonTitle = "",
            isSavingLesson = false,
            onStartEditTopic = {},
            onEditingTopicNameChange = {},
            onCancelEditTopic = {},
            onConfirmEditTopic = {},
            onRequestDeleteTopic = {},
            onToggleExpand = {},
            onNewLessonNumberChange = {},
            onNewLessonTitleChange = {},
            onClickAddLesson = {},
            onStartEditLesson = {},
            onEditingLessonNumberChange = {},
            onEditingLessonTitleChange = {},
            onCancelEditLesson = {},
            onConfirmEditLesson = {},
            onRequestDeleteLesson = {}
        )
    }
}
