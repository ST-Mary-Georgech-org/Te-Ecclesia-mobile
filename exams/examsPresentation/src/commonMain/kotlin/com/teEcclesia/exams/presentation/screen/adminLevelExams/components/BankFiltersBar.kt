package com.teEcclesia.exams.presentation.screen.adminLevelExams.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.shared.mapper.formatLessonLabel
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_difficulties
import teecclesia.designsystem.generated.resources.all_lessons
import teecclesia.designsystem.generated.resources.all_topics
import teecclesia.designsystem.generated.resources.all_types
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.manage_topics
import teecclesia.designsystem.generated.resources.search_questions_hint

@Composable
fun BankFiltersBar(
    searchQuery: String,
    selectedTopic: QuestionTopic?,
    selectedLesson: QuestionTopicLesson?,
    selectedType: QuestionType?,
    selectedDifficulty: QuestionDifficulty?,
    onSearchQueryChange: (String) -> Unit,
    onClickTopicFilter: () -> Unit,
    onClickLessonFilter: () -> Unit,
    onClickTypeFilter: () -> Unit,
    onClickDifficultyFilter: () -> Unit,
    onClickManageTopics: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CustomTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            labelText = stringResource(Res.string.search_questions_hint),
            leadingIcon = painterResource(Res.drawable.ic_search),
            trailingIcon = if (searchQuery.isNotEmpty()) painterResource(Res.drawable.ic_close) else null,
            onTrailingIconClick = if (searchQuery.isNotEmpty()) {
                { onSearchQueryChange("") }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTopic != null,
                onClick = onClickTopicFilter,
                label = {
                    Text(
                        text = selectedTopic?.name ?: stringResource(Res.string.all_topics),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )

            if (selectedTopic != null && selectedTopic.lessons.isNotEmpty()) {
                FilterChip(
                    selected = selectedLesson != null,
                    onClick = onClickLessonFilter,
                    label = {
                        Text(
                            text = if (selectedLesson != null) {
                                formatLessonLabel(selectedLesson.lessonNumber, selectedLesson.title)
                            } else {
                                stringResource(Res.string.all_lessons)
                            },
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onSurface
                        )
                    }
                )
            }

            FilterChip(
                selected = selectedType != null,
                onClick = onClickTypeFilter,
                label = {
                    Text(
                        text = stringResource(
                            selectedType?.toLabelResource() ?: Res.string.all_types
                        ),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )

            FilterChip(
                selected = selectedDifficulty != null,
                onClick = onClickDifficultyFilter,
                label = {
                    Text(
                        text = stringResource(
                            selectedDifficulty?.toLabelResource() ?: Res.string.all_difficulties
                        ),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurface
                    )
                }
            )

            FilterChip(
                selected = false,
                onClick = onClickManageTopics,
                label = {
                    Text(
                        text = stringResource(Res.string.manage_topics),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.primary
                    )
                }
            )
        }
    }
}

@Preview
@Composable
private fun BankFiltersBarPreview() {
    Theme {
        BankFiltersBar(
            searchQuery = "",
            selectedTopic = QuestionTopic(id = 1L, levelId = 1L, name = "طقس", lessons = emptyList()),
            selectedLesson = null,
            selectedType = QuestionType.MULTIPLE_CHOICE_SINGLE,
            selectedDifficulty = null,
            onSearchQueryChange = {},
            onClickTopicFilter = {},
            onClickLessonFilter = {},
            onClickTypeFilter = {},
            onClickDifficultyFilter = {},
            onClickManageTopics = {}
        )
    }
}
