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
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_lessons
import teecclesia.designsystem.generated.resources.lessons

@Composable
fun LessonPickerSheet(
    isVisible: Boolean,
    title: String,
    lessons: List<QuestionTopicLesson>,
    selectedLesson: QuestionTopicLesson?,
    nullOptionLabel: String,
    onSelectLesson: (QuestionTopicLesson?) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        LessonPickerSheetContent(
            title = title,
            lessons = lessons,
            selectedLesson = selectedLesson,
            nullOptionLabel = nullOptionLabel,
            onSelectLesson = onSelectLesson
        )
    }
}

@Composable
fun LessonPickerSheet(
    isVisible: Boolean,
    title: String,
    lessons: List<QuestionTopicLesson>,
    selectedLessons: List<QuestionTopicLesson>,
    onToggleLesson: (QuestionTopicLesson) -> Unit,
    onSelectAllLessons: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        LessonPickerSheetContent(
            title = title,
            lessons = lessons,
            selectedLessons = selectedLessons,
            onToggleLesson = onToggleLesson,
            onSelectAllLessons = onSelectAllLessons
        )
    }
}

@Composable
fun LessonPickerSheetContent(
    title: String,
    lessons: List<QuestionTopicLesson>,
    selectedLesson: QuestionTopicLesson?,
    nullOptionLabel: String,
    onSelectLesson: (QuestionTopicLesson?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "null_lesson") {
                SingleSelectLessonRow(
                    label = nullOptionLabel,
                    isSelected = selectedLesson == null,
                    onClick = { onSelectLesson(null) }
                )
            }

            items(
                items = lessons,
                key = { it.id }
            ) { lesson ->
                SingleSelectLessonRow(
                    label = formatLessonLabel(lesson.lessonNumber, lesson.title),
                    isSelected = selectedLesson?.id == lesson.id,
                    onClick = { onSelectLesson(lesson) }
                )
            }
        }
    }
}

@Composable
fun LessonPickerSheetContent(
    title: String,
    lessons: List<QuestionTopicLesson>,
    selectedLessons: List<QuestionTopicLesson>,
    onToggleLesson: (QuestionTopicLesson) -> Unit,
    onSelectAllLessons: () -> Unit
) {
    val selectedIds = selectedLessons.map { it.id }.toSet()
    val allSelected = selectedIds.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "all_lessons") {
                MultiSelectLessonRow(
                    label = stringResource(Res.string.all_lessons),
                    isChecked = allSelected,
                    onClick = onSelectAllLessons
                )
            }

            items(
                items = lessons,
                key = { it.id }
            ) { lesson ->
                MultiSelectLessonRow(
                    label = formatLessonLabel(lesson.lessonNumber, lesson.title),
                    isChecked = lesson.id in selectedIds,
                    onClick = { onToggleLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun SingleSelectLessonRow(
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
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MultiSelectLessonRow(
    label: String,
    isChecked: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isChecked) Theme.colorScheme.surfaceVariant else Theme.colorScheme.surface
    val borderColor = if (isChecked) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant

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
        Checkbox(
            checked = isChecked,
            onCheckedChange = { onClick() }
        )
        Text(
            text = label,
            style = Theme.typography.bodyLarge,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview
@Composable
private fun LessonPickerSheetSinglePreview() {
    Theme {
        LessonPickerSheetContent(
            title = stringResource(Res.string.lessons),
            lessons = listOf(
                QuestionTopicLesson(id = 1L, topicId = 1L, lessonNumber = 1, title = "مقدمة الطقس"),
                QuestionTopicLesson(id = 2L, topicId = 1L, lessonNumber = 2, title = null)
            ),
            selectedLesson = QuestionTopicLesson(id = 1L, topicId = 1L, lessonNumber = 1, title = "مقدمة الطقس"),
            nullOptionLabel = stringResource(Res.string.all_lessons),
            onSelectLesson = {}
        )
    }
}

@Preview
@Composable
private fun LessonPickerSheetMultiPreview() {
    Theme {
        LessonPickerSheetContent(
            title = stringResource(Res.string.lessons),
            lessons = listOf(
                QuestionTopicLesson(id = 1L, topicId = 1L, lessonNumber = 1, title = "مقدمة الطقس"),
                QuestionTopicLesson(id = 2L, topicId = 1L, lessonNumber = 2, title = null)
            ),
            selectedLessons = listOf(
                QuestionTopicLesson(id = 1L, topicId = 1L, lessonNumber = 1, title = "مقدمة الطقس")
            ),
            onToggleLesson = {},
            onSelectAllLessons = {}
        )
    }
}
