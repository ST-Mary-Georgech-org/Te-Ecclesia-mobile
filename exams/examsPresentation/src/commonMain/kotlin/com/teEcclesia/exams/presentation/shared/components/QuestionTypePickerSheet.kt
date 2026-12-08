package com.teEcclesia.exams.presentation.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.shared.mapper.toDescriptionResource
import com.teEcclesia.exams.presentation.shared.mapper.toGradingBadgeResource
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_types
import teecclesia.designsystem.generated.resources.badge_adults_only
import teecclesia.designsystem.generated.resources.question_category_interactive
import teecclesia.designsystem.generated.resources.question_category_media
import teecclesia.designsystem.generated.resources.question_category_text
import teecclesia.designsystem.generated.resources.select_question_type

private data class QuestionTypeCategory(
    val titleRes: StringResource,
    val types: List<QuestionType>
)

private val QUESTION_TYPE_CATEGORIES = listOf(
    QuestionTypeCategory(
        titleRes = Res.string.question_category_interactive,
        types = listOf(
            QuestionType.MULTIPLE_CHOICE_SINGLE,
            QuestionType.MULTIPLE_CHOICE_MULTI,
            QuestionType.TRUE_FALSE,
            QuestionType.MATCHING,
            QuestionType.ORDERING
        )
    ),
    QuestionTypeCategory(
        titleRes = Res.string.question_category_text,
        types = listOf(
            QuestionType.SHORT_ANSWER,
            QuestionType.FILL_IN_THE_BLANK,
            QuestionType.ESSAY
        )
    ),
    QuestionTypeCategory(
        titleRes = Res.string.question_category_media,
        types = listOf(
            QuestionType.FILE_UPLOAD,
            QuestionType.AUDIO_RECORDING
        )
    )
)

@Composable
fun QuestionTypePickerSheet(
    isVisible: Boolean,
    selectedType: QuestionType?,
    includeAllOption: Boolean,
    onSelectType: (QuestionType?) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        QuestionTypePickerSheetContent(
            selectedType = selectedType,
            includeAllOption = includeAllOption,
            onSelectType = onSelectType
        )
    }
}

@Composable
fun QuestionTypePickerSheetContent(
    selectedType: QuestionType?,
    includeAllOption: Boolean,
    onSelectType: (QuestionType?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.select_question_type),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (includeAllOption) {
                item(key = "all_types") {
                    QuestionTypeOptionRow(
                        title = stringResource(Res.string.all_types),
                        description = null,
                        badge = null,
                        isAdultsOnly = false,
                        isSelected = selectedType == null,
                        onClick = { onSelectType(null) }
                    )
                }
            }

            QUESTION_TYPE_CATEGORIES.forEach { category ->
                item(key = "cat_${category.titleRes}") {
                    Text(
                        text = stringResource(category.titleRes),
                        style = Theme.typography.titleSmall,
                        color = Theme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(
                    items = category.types,
                    key = { it.name }
                ) { type ->
                    QuestionTypeOptionRow(
                        title = stringResource(type.toLabelResource()),
                        description = stringResource(type.toDescriptionResource()),
                        badge = stringResource(type.toGradingBadgeResource()),
                        isAdultsOnly = type == QuestionType.AUDIO_RECORDING,
                        isSelected = selectedType == type,
                        onClick = { onSelectType(type) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionTypeOptionRow(
    title: String,
    description: String?,
    badge: String?,
    isAdultsOnly: Boolean,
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
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground
                )
                if (badge != null) {
                    ExamTagBadge(text = badge, color = Theme.colorScheme.primary)
                }
                if (isAdultsOnly) {
                    ExamTagBadge(
                        text = stringResource(Res.string.badge_adults_only),
                        color = Theme.colorScheme.tertiary
                    )
                }
            }
            if (description != null) {
                Text(
                    text = description,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview
@Composable
private fun QuestionTypePickerSheetPreview() {
    Theme {
        QuestionTypePickerSheetContent(
            selectedType = QuestionType.MULTIPLE_CHOICE_SINGLE,
            includeAllOption = false,
            onSelectType = {}
        )
    }
}
