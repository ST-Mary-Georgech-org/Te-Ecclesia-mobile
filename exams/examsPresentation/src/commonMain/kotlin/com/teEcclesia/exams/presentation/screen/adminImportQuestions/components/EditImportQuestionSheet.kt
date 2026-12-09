package com.teEcclesia.exams.presentation.screen.adminImportQuestions.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SaveBankQuestionOptionParam
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.AdminImportQuestionsInteractionListener
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.EditImportQuestionDraft
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.ImportQuestionFilter
import com.teEcclesia.exams.presentation.screen.adminImportQuestions.toStringResource
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.accepted_answers_label
import teecclesia.designsystem.generated.resources.add_accepted_answer
import teecclesia.designsystem.generated.resources.add_option
import teecclesia.designsystem.generated.resources.add_pair
import teecclesia.designsystem.generated.resources.allowed_file_types
import teecclesia.designsystem.generated.resources.auto_graded_toggle
import teecclesia.designsystem.generated.resources.blank_index_label
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.edit_imported_question
import teecclesia.designsystem.generated.resources.hint_optional
import teecclesia.designsystem.generated.resources.left_item_label
import teecclesia.designsystem.generated.resources.lesson_number_label
import teecclesia.designsystem.generated.resources.lesson_title_label
import teecclesia.designsystem.generated.resources.matching_pairs_label
import teecclesia.designsystem.generated.resources.max_audio_duration_seconds
import teecclesia.designsystem.generated.resources.options_label
import teecclesia.designsystem.generated.resources.ordering_items_label
import teecclesia.designsystem.generated.resources.question_points_label
import teecclesia.designsystem.generated.resources.question_text_label
import teecclesia.designsystem.generated.resources.remove
import teecclesia.designsystem.generated.resources.right_item_label
import teecclesia.designsystem.generated.resources.save_changes
import teecclesia.designsystem.generated.resources.topic_name_label
import teecclesia.designsystem.generated.resources.true_false_answer_label

@Composable
fun EditImportQuestionSheet(
    draft: EditImportQuestionDraft?,
    listener: AdminImportQuestionsInteractionListener
) {
    BottomSheet(
        isVisible = draft != null,
        onDismiss = listener::onDismissEditSheet
    ) {
        if (draft != null) {
            EditImportQuestionSheetContent(
                draft = draft,
                listener = listener
            )
        }
    }
}

@Composable
fun EditImportQuestionSheetContent(
    draft: EditImportQuestionDraft,
    listener: AdminImportQuestionsInteractionListener
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.edit_imported_question, draft.rowNumber),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "type_selector") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuestionType.entries.forEach { type ->
                        FilterChip(
                            selected = draft.questionType == type,
                            onClick = { listener.onEditDraftQuestionTypeChange(type) },
                            label = {
                                Text(
                                    text = stringResource(type.toLabelResource()),
                                    style = Theme.typography.labelSmall,
                                    color = Theme.colorScheme.onSurface
                                )
                            }
                        )
                    }
                }
            }

            item(key = "difficulty_selector") {
                AppSegmentedControl(
                    options = QuestionDifficulty.entries,
                    selectedOption = draft.difficulty ?: QuestionDifficulty.EASY,
                    onOptionSelected = listener::onEditDraftDifficultyChange,
                    getName = { toLabelResource() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item(key = "topic_lesson_fields") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomTextField(
                        value = draft.topicName,
                        onValueChange = listener::onEditDraftTopicNameChange,
                        labelText = stringResource(Res.string.topic_name_label),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CustomTextField(
                            value = draft.lessonNumberText,
                            onValueChange = listener::onEditDraftLessonNumberChange,
                            labelText = stringResource(Res.string.lesson_number_label),
                            modifier = Modifier.weight(1f)
                        )
                        CustomTextField(
                            value = draft.lessonTitle,
                            onValueChange = listener::onEditDraftLessonTitleChange,
                            labelText = stringResource(Res.string.lesson_title_label),
                            modifier = Modifier.weight(2f)
                        )
                    }
                }
            }

            item(key = "question_text_points") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomTextField(
                        value = draft.questionText,
                        onValueChange = listener::onEditDraftQuestionTextChange,
                        labelText = stringResource(Res.string.question_text_label),
                        modifier = Modifier.fillMaxWidth()
                    )
                    CustomTextField(
                        value = draft.basePointsText,
                        onValueChange = listener::onEditDraftBasePointsChange,
                        labelText = stringResource(Res.string.question_points_label),
                        modifier = Modifier.fillMaxWidth()
                    )
                    CustomTextField(
                        value = draft.hint,
                        onValueChange = listener::onEditDraftHintChange,
                        labelText = stringResource(Res.string.hint_optional),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (draft.questionType) {
                QuestionType.MULTIPLE_CHOICE_SINGLE,
                QuestionType.MULTIPLE_CHOICE_MULTI -> {
                    item(key = "options_header") {
                        Text(
                            text = stringResource(Res.string.options_label),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                    itemsIndexed(draft.options) { index, option ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustomTextField(
                                    value = option.optionText,
                                    onValueChange = { listener.onEditDraftOptionTextChange(index, it) },
                                    labelText = "#${index + 1}",
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = option.isCorrect,
                                    onClick = { listener.onEditDraftOptionCorrectToggle(index) },
                                    label = {
                                        Text(
                                            text = if (option.isCorrect) "✓" else "○",
                                            style = Theme.typography.labelMedium,
                                            color = Theme.colorScheme.onSurface
                                        )
                                    }
                                )
                                AppButton(
                                    type = AppButtonType.Secondary,
                                    size = AppButtonSize.Small,
                                    text = stringResource(Res.string.remove),
                                    onClick = { listener.onEditDraftRemoveOption(index) }
                                )
                            }
                        }
                    }
                    item(key = "add_option") {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.add_option),
                            onClick = listener::onEditDraftAddOption
                        )
                    }
                }

                QuestionType.TRUE_FALSE -> {
                    item(key = "true_false") {
                        LabeledToggleRow(
                            label = stringResource(Res.string.true_false_answer_label),
                            checked = draft.correctBoolean == true,
                            onCheckedChange = listener::onEditDraftCorrectBooleanChange
                        )
                    }
                }

                QuestionType.MATCHING -> {
                    item(key = "matching_header") {
                        Text(
                            text = stringResource(Res.string.matching_pairs_label),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                    itemsIndexed(draft.options) { index, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CustomTextField(
                                value = pair.optionText,
                                onValueChange = { listener.onEditDraftOptionTextChange(index, it) },
                                labelText = stringResource(Res.string.left_item_label),
                                modifier = Modifier.weight(1f)
                            )
                            CustomTextField(
                                value = pair.matchText.orEmpty(),
                                onValueChange = { listener.onEditDraftOptionMatchTextChange(index, it) },
                                labelText = stringResource(Res.string.right_item_label),
                                modifier = Modifier.weight(1f)
                            )
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.remove),
                                onClick = { listener.onEditDraftRemoveOption(index) }
                            )
                        }
                    }
                    item(key = "add_pair") {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.add_pair),
                            onClick = listener::onEditDraftAddOption
                        )
                    }
                }

                QuestionType.ORDERING -> {
                    item(key = "ordering_header") {
                        Text(
                            text = stringResource(Res.string.ordering_items_label),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                    itemsIndexed(draft.options) { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CustomTextField(
                                value = item.optionText,
                                onValueChange = { listener.onEditDraftOptionTextChange(index, it) },
                                labelText = "#${index + 1}",
                                modifier = Modifier.weight(1f)
                            )
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.remove),
                                onClick = { listener.onEditDraftRemoveOption(index) }
                            )
                        }
                    }
                    item(key = "add_ordering") {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.add_option),
                            onClick = listener::onEditDraftAddOption
                        )
                    }
                }

                QuestionType.SHORT_ANSWER,
                QuestionType.FILL_IN_THE_BLANK -> {
                    if (draft.questionType == QuestionType.SHORT_ANSWER) {
                        item(key = "auto_graded") {
                            LabeledToggleRow(
                                label = stringResource(Res.string.auto_graded_toggle),
                                checked = draft.isAutoGraded,
                                onCheckedChange = listener::onEditDraftAutoGradedChange
                            )
                        }
                    }
                    item(key = "accepted_header") {
                        Text(
                            text = stringResource(Res.string.accepted_answers_label),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                    itemsIndexed(draft.acceptedAnswers) { index, ans ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CustomTextField(
                                value = ans.acceptedText,
                                onValueChange = { listener.onEditDraftAcceptedAnswerChange(index, it) },
                                labelText = stringResource(Res.string.blank_index_label, ans.blankIndex),
                                modifier = Modifier.weight(1f)
                            )
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.remove),
                                onClick = { listener.onEditDraftRemoveAcceptedAnswer(index) }
                            )
                        }
                    }
                    item(key = "add_accepted") {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.add_accepted_answer),
                            onClick = listener::onEditDraftAddAcceptedAnswer
                        )
                    }
                }

                QuestionType.FILE_UPLOAD -> {
                    item(key = "file_types") {
                        CustomTextField(
                            value = draft.allowedFileTypes,
                            onValueChange = listener::onEditDraftAllowedFileTypesChange,
                            labelText = stringResource(Res.string.allowed_file_types),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                QuestionType.AUDIO_RECORDING -> {
                    item(key = "audio_duration") {
                        CustomTextField(
                            value = draft.maxAudioDurationText,
                            onValueChange = listener::onEditDraftMaxAudioDurationChange,
                            labelText = stringResource(Res.string.max_audio_duration_seconds),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                QuestionType.ESSAY,
                null -> Unit
            }
        }

        if (draft.validationErrors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            draft.validationErrors.forEach { error ->
                Text(
                    text = stringResource(error.toStringResource()),
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Large,
                text = stringResource(Res.string.cancel),
                onClick = listener::onDismissEditSheet,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Large,
                text = stringResource(Res.string.save_changes),
                state = if (draft.validationErrors.isEmpty()) AppButtonState.Enabled else AppButtonState.Disabled,
                onClick = listener::onSaveEditSheet,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun EditImportQuestionSheetContentPreview() {
    Theme {
        EditImportQuestionSheetContent(
            draft = EditImportQuestionDraft(
                rowNumber = 2,
                topicId = null,
                topicName = "الطقس",
                lessonId = null,
                lessonNumberText = "1",
                lessonTitle = "مقدمة",
                isNewTopic = true,
                isNewLesson = false,
                questionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
                difficulty = QuestionDifficulty.EASY,
                questionText = "ما هو لون الستائر؟",
                basePointsText = "2.0",
                hint = "",
                isAutoGraded = true,
                shuffleOptions = true,
                allowPartialCredit = false,
                correctBoolean = null,
                caseSensitive = false,
                normalizeArabic = true,
                normalizeCopticDiacritics = false,
                allowedFileTypes = "",
                maxAudioDurationText = "",
                options = listOf(
                    SaveBankQuestionOptionParam("أبيض", null, null, 1, null, true),
                    SaveBankQuestionOptionParam("أحمر", null, null, 2, null, false)
                ),
                acceptedAnswers = emptyList(),
                validationErrors = emptyList()
            ),
            listener = object : AdminImportQuestionsInteractionListener {
                override fun onClickBack() = Unit
                override fun onClickDownloadTemplate() = Unit
                override fun onClickSelectExcelFile() = Unit
                override fun onSelectFilter(filter: ImportQuestionFilter) = Unit
                override fun onToggleNewTopicsExpanded() = Unit
                override fun onClickEditItem(item: ParsedImportQuestionItem) = Unit
                override fun onClickRemoveItem(item: ParsedImportQuestionItem) = Unit
                override fun onClickExcludeInvalidRows() = Unit
                override fun onClickConfirmImport() = Unit
                override fun onDismissEditSheet() = Unit
                override fun onSaveEditSheet() = Unit
                override fun onEditDraftTopicNameChange(value: String) = Unit
                override fun onEditDraftLessonNumberChange(value: String) = Unit
                override fun onEditDraftLessonTitleChange(value: String) = Unit
                override fun onEditDraftQuestionTypeChange(type: QuestionType) = Unit
                override fun onEditDraftDifficultyChange(difficulty: QuestionDifficulty) = Unit
                override fun onEditDraftQuestionTextChange(value: String) = Unit
                override fun onEditDraftBasePointsChange(value: String) = Unit
                override fun onEditDraftHintChange(value: String) = Unit
                override fun onEditDraftCorrectBooleanChange(value: Boolean) = Unit
                override fun onEditDraftAutoGradedChange(value: Boolean) = Unit
                override fun onEditDraftAllowedFileTypesChange(value: String) = Unit
                override fun onEditDraftMaxAudioDurationChange(value: String) = Unit
                override fun onEditDraftOptionTextChange(index: Int, text: String) = Unit
                override fun onEditDraftOptionMatchTextChange(index: Int, matchText: String) = Unit
                override fun onEditDraftOptionCorrectToggle(index: Int) = Unit
                override fun onEditDraftAddOption() = Unit
                override fun onEditDraftRemoveOption(index: Int) = Unit
                override fun onEditDraftAcceptedAnswerChange(index: Int, text: String) = Unit
                override fun onEditDraftAddAcceptedAnswer() = Unit
                override fun onEditDraftRemoveAcceptedAnswer(index: Int) = Unit
            }
        )
    }
}
