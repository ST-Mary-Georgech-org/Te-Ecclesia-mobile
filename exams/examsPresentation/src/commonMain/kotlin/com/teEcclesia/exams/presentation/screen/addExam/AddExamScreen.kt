package com.teEcclesia.exams.presentation.screen.addExam

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.dialog.DatePicker
import com.teEcclesia.designsystem.components.dialog.TimePickerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminBlockedUser
import com.teEcclesia.exams.domain.model.AdminExamAttendanceEvent
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.presentation.screen.addExam.components.BlueprintRuleCard
import com.teEcclesia.exams.presentation.screen.addExam.components.ExamBlockingSection
import com.teEcclesia.exams.presentation.screen.addExam.components.ExamDateTimePickerSection
import com.teEcclesia.exams.presentation.screen.addExam.components.PinBankQuestionSheet
import com.teEcclesia.exams.presentation.screen.addExam.components.PinnedQuestionCard
import com.teEcclesia.exams.presentation.screen.addExam.components.SelectAttendanceEventsSheet
import com.teEcclesia.exams.presentation.screen.addExam.components.SelectBlockedUsersSheet
import com.teEcclesia.exams.presentation.screen.addExam.components.SelectDeaconsYearsSheet
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.exams.presentation.shared.components.DifficultyPickerSheet
import com.teEcclesia.exams.presentation.shared.components.ExamSelectorField
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.components.LessonPickerSheet
import com.teEcclesia.exams.presentation.shared.components.QuestionTypePickerSheet
import com.teEcclesia.exams.presentation.shared.components.TakeExamShimmer
import com.teEcclesia.exams.presentation.shared.components.TopicPickerSheet
import com.teEcclesia.lookups.domain.model.LookupResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_blueprint_rule
import teecclesia.designsystem.generated.resources.add_exam
import teecclesia.designsystem.generated.resources.all_topics
import teecclesia.designsystem.generated.resources.default_exam_topic
import teecclesia.designsystem.generated.resources.default_exam_topic_hint
import teecclesia.designsystem.generated.resources.edit_exam
import teecclesia.designsystem.generated.resources.end_date_time
import teecclesia.designsystem.generated.resources.end_time_must_be_after_start_time
import teecclesia.designsystem.generated.resources.end_time_must_not_be_before_start_time
import teecclesia.designsystem.generated.resources.error_exam_end_required
import teecclesia.designsystem.generated.resources.error_exam_rules_invalid
import teecclesia.designsystem.generated.resources.error_exam_score_invalid
import teecclesia.designsystem.generated.resources.error_exam_start_required
import teecclesia.designsystem.generated.resources.error_exam_structure_required
import teecclesia.designsystem.generated.resources.error_exam_title_required
import teecclesia.designsystem.generated.resources.error_exam_years_required
import teecclesia.designsystem.generated.resources.exam_audio_kids_scaling_notice
import teecclesia.designsystem.generated.resources.exam_date_end_label
import teecclesia.designsystem.generated.resources.exam_date_start_label
import teecclesia.designsystem.generated.resources.exam_description
import teecclesia.designsystem.generated.resources.exam_duration_minutes_helper
import teecclesia.designsystem.generated.resources.exam_duration_minutes_label
import teecclesia.designsystem.generated.resources.exam_mode_label
import teecclesia.designsystem.generated.resources.exam_passing_score_label
import teecclesia.designsystem.generated.resources.exam_resource_title_hint
import teecclesia.designsystem.generated.resources.exam_resource_title_label
import teecclesia.designsystem.generated.resources.exam_resource_url_hint
import teecclesia.designsystem.generated.resources.exam_resource_url_label
import teecclesia.designsystem.generated.resources.exam_structure_title
import teecclesia.designsystem.generated.resources.exam_summary_line
import teecclesia.designsystem.generated.resources.exam_title
import teecclesia.designsystem.generated.resources.exam_total_score_label
import teecclesia.designsystem.generated.resources.failed_to_load_exam_details
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.lessons
import teecclesia.designsystem.generated.resources.level_label
import teecclesia.designsystem.generated.resources.no_rules_or_pinned_hint
import teecclesia.designsystem.generated.resources.passing_score_helper
import teecclesia.designsystem.generated.resources.pin_bank_question
import teecclesia.designsystem.generated.resources.save_exam
import teecclesia.designsystem.generated.resources.select_target_years
import teecclesia.designsystem.generated.resources.shuffle_questions_label
import teecclesia.designsystem.generated.resources.show_question_points_label
import teecclesia.designsystem.generated.resources.start_date_time
import teecclesia.designsystem.generated.resources.target_deacons_years
import teecclesia.designsystem.generated.resources.topics

@Composable
fun AddExamScreen(
    levelId: Long,
    levelName: String,
    examId: Long? = null,
    viewModel: AddExamViewModel = koinViewModel(
        parameters = { parametersOf(levelId, levelName, examId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AddExamContent(state = state, listener = viewModel)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExamContent(
    state: AddExamUiState,
    listener: AddExamInteractionListener
) {
    val ruleValidations = state.computeRuleValidations()
    val editingRule = state.structureItems
        .filterIsInstance<BlueprintRuleItem>()
        .firstOrNull { it.localId == state.editingRuleLocalId }
    val pinnedIds = state.structureItems
        .filterIsInstance<PinnedQuestionItem>()
        .map { it.question.id }
        .toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(
                if (state.examId != null) Res.string.edit_exam else Res.string.add_exam
            ),
            onClickBack = listener::onClickBack
        )

        when {
            state.isLoadingExam -> {
                TakeExamShimmer(modifier = Modifier.weight(1f))
            }

            state.isLoadError -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_exam_details),
                    onRetry = listener::onReload,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Theme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.level_label, state.levelName),
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.exam_mode_label),
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground
                )
                if (state.examId == null) {
                    AppSegmentedControl(
                        options = ExamType.entries,
                        selectedOption = state.examType,
                        onOptionSelected = listener::onExamTypeChange,
                        getName = ExamType::toLabelResource,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    ExamTagBadge(
                        text = stringResource(state.examType.toLabelResource()),
                        color = Theme.colorScheme.primary
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CustomTextField(
                    value = state.title,
                    onValueChange = listener::onTitleChange,
                    labelText = stringResource(Res.string.exam_title),
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.showValidationErrors && state.title.isBlank()) {
                    Text(
                        text = stringResource(Res.string.error_exam_title_required),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                }
            }

            CustomTextField(
                value = state.description,
                onValueChange = listener::onDescriptionChange,
                labelText = stringResource(Res.string.exam_description),
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.examType == ExamType.ONLINE) {
                ExamSelectorField(
                    label = stringResource(Res.string.default_exam_topic),
                    value = state.defaultTopic?.name ?: stringResource(Res.string.default_exam_topic_hint),
                    onClick = listener::onClickDefaultTopic
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CustomTextField(
                    value = state.totalScoreText,
                    onValueChange = listener::onTotalScoreChange,
                    labelText = stringResource(Res.string.exam_total_score_label),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.showValidationErrors && state.parsedTotalScore() == null) {
                    Text(
                        text = stringResource(Res.string.error_exam_score_invalid),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CustomTextField(
                    value = state.passingScoreText,
                    onValueChange = listener::onPassingScoreChange,
                    labelText = stringResource(Res.string.exam_passing_score_label),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                val passingScoreError = state.passingScoreValidationError()
                if (passingScoreError != null) {
                    Text(
                        text = stringResource(passingScoreError),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.passing_score_helper),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.examType == ExamType.ONLINE) {
                LabeledToggleRow(
                    label = stringResource(Res.string.shuffle_questions_label),
                    checked = state.shuffleQuestions,
                    onCheckedChange = listener::onShuffleQuestionsChange
                )
                LabeledToggleRow(
                    label = stringResource(Res.string.show_question_points_label),
                    checked = state.showQuestionPoints,
                    onCheckedChange = listener::onShowQuestionPointsChange
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CustomTextField(
                        value = state.resourceUrlText,
                        onValueChange = listener::onResourceUrlChange,
                        labelText = stringResource(Res.string.exam_resource_url_label),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val resourceUrlError = state.resourceUrlValidationError()
                    if (resourceUrlError != null) {
                        Text(
                            text = stringResource(resourceUrlError),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.exam_resource_url_hint),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (state.resourceUrlText.isNotBlank()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CustomTextField(
                            value = state.resourceLabelText,
                            onValueChange = listener::onResourceLabelChange,
                            labelText = stringResource(Res.string.exam_resource_title_label),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = stringResource(Res.string.exam_resource_title_hint),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.target_deacons_years),
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground
                )

                AppButton(
                    type = AppButtonType.Secondary,
                    text = stringResource(Res.string.select_target_years),
                    onClick = listener::onClickSelectYears,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.selectedYears.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.selectedYears.forEach { year ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Theme.colorScheme.surfaceVariant)
                                    .border(
                                        1.dp,
                                        Theme.colorScheme.outlineVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = year.name,
                                    style = Theme.typography.bodyMedium,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    painter = painterResource(Res.drawable.ic_close),
                                    contentDescription = null,
                                    tint = Theme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickableNoRipple { listener.onRemoveYear(year) }
                                )
                            }
                        }
                    }
                }
                if (state.showValidationErrors && state.selectedYears.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.error_exam_years_required),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.error
                    )
                }
            }

            ExamDateTimePickerSection(
                title = stringResource(
                    if (state.examType == ExamType.DIRECT_GRADE) {
                        Res.string.exam_date_start_label
                    } else {
                        Res.string.start_date_time
                    }
                ),
                selectedDate = state.startDate,
                selectedTime = state.startTime,
                onClickDate = listener::onClickStartDate,
                onClickTime = listener::onClickStartTime,
                errorText = if (state.showValidationErrors && (state.startDate == null || state.startTime == null)) {
                    stringResource(Res.string.error_exam_start_required)
                } else {
                    null
                }
            )

            ExamDateTimePickerSection(
                title = stringResource(
                    if (state.examType == ExamType.DIRECT_GRADE) {
                        Res.string.exam_date_end_label
                    } else {
                        Res.string.end_date_time
                    }
                ),
                selectedDate = state.endDate,
                selectedTime = state.endTime,
                onClickDate = listener::onClickEndDate,
                onClickTime = listener::onClickEndTime,
                errorText = when {
                    state.examType == ExamType.ONLINE && state.isEndBeforeOrEqualStart() -> {
                        stringResource(Res.string.end_time_must_be_after_start_time)
                    }

                    state.examType == ExamType.DIRECT_GRADE && state.isEndBeforeStart() -> {
                        stringResource(Res.string.end_time_must_not_be_before_start_time)
                    }

                    state.showValidationErrors && (state.endDate == null || state.endTime == null) -> {
                        stringResource(Res.string.error_exam_end_required)
                    }

                    else -> null
                }
            )

            if (state.examType == ExamType.ONLINE) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CustomTextField(
                        value = state.durationMinutesText,
                        onValueChange = listener::onDurationMinutesChange,
                        labelText = stringResource(Res.string.exam_duration_minutes_label),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val durationError = state.durationMinutesValidationError()
                    if (durationError != null) {
                        Text(
                            text = stringResource(durationError),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.exam_duration_minutes_helper),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (state.examType == ExamType.ONLINE) {
                Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.exam_structure_title),
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground
                )

                if (state.structureItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Theme.colorScheme.surface)
                            .border(
                                1.dp,
                                Theme.colorScheme.outlineVariant,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.no_rules_or_pinned_hint),
                            style = Theme.typography.bodyMedium,
                            color = Theme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    state.structureItems.forEachIndexed { index, item ->
                        val canMoveUp = index > 0
                        val canMoveDown = index < state.structureItems.lastIndex
                        when (item) {
                            is BlueprintRuleItem -> BlueprintRuleCard(
                                orderIndex = index + 1,
                                rule = item,
                                validationStatus = ruleValidations[item.localId],
                                canMoveUp = canMoveUp,
                                canMoveDown = canMoveDown,
                                onMoveUp = { listener.onMoveStructureItemUp(item.localId) },
                                onMoveDown = { listener.onMoveStructureItemDown(item.localId) },
                                onDelete = { listener.onRemoveStructureItem(item.localId) },
                                onClickTopic = { listener.onClickRuleTopic(item.localId) },
                                onClickLessons = { listener.onClickRuleLessons(item.localId) },
                                onClickType = { listener.onClickRuleType(item.localId) },
                                onClickDifficulty = { listener.onClickRuleDifficulty(item.localId) },
                                onCountChange = { listener.onRuleCountChange(item.localId, it) }
                            )

                            is PinnedQuestionItem -> PinnedQuestionCard(
                                orderIndex = index + 1,
                                question = item.question,
                                canMoveUp = canMoveUp,
                                canMoveDown = canMoveDown,
                                onMoveUp = { listener.onMoveStructureItemUp(item.localId) },
                                onMoveDown = { listener.onMoveStructureItemDown(item.localId) },
                                onDelete = { listener.onRemoveStructureItem(item.localId) }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Theme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.exam_summary_line,
                                state.totalQuestions(),
                                state.totalRandomQuestions(),
                                state.totalPinnedQuestions(),
                                state.totalScoreText.ifBlank { "0" }
                            ),
                            style = Theme.typography.titleSmall,
                            color = Theme.colorScheme.primary
                        )
                    }

                    if (state.hasAudioQuestions()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Theme.colorScheme.tertiary.copy(alpha = 0.1f))
                                .border(
                                    1.dp,
                                    Theme.colorScheme.tertiary.copy(alpha = 0.35f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    Res.string.exam_audio_kids_scaling_notice,
                                    state.totalScoreText.ifBlank { "0" }
                                ),
                                style = Theme.typography.bodySmall,
                                color = Theme.colorScheme.tertiary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_blueprint_rule),
                        onClick = listener::onClickAddBlueprintRule,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.pin_bank_question),
                        onClick = listener::onClickPinQuestion,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (state.showValidationErrors) {
                    val structureErrorRes = when {
                        state.structureItems.isEmpty() -> Res.string.error_exam_structure_required
                        state.hasInvalidRules() -> Res.string.error_exam_rules_invalid
                        else -> null
                    }
                    if (structureErrorRes != null) {
                        Text(
                            text = stringResource(structureErrorRes),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.error
                        )
                    }
                }
            }

            ExamBlockingSection(
                blockedUsers = state.blockedUsers,
                minAttendancePercentageText = state.minAttendancePercentageText,
                selectedAttendanceEvents = state.selectedAttendanceEvents,
                attendanceValidationError = state.attendanceBlockingValidationError(),
                onClickSelectBlockedUsers = listener::onClickSelectBlockedUsers,
                onRemoveBlockedUser = listener::onRemoveBlockedUser,
                onMinAttendancePercentageChange = listener::onMinAttendancePercentageChange,
                onClickSelectAttendanceEvents = listener::onClickSelectAttendanceEvents,
                onRemoveAttendanceEvent = listener::onRemoveAttendanceEvent
            )
            }

            val inlineSaveError = if (state.showValidationErrors) {
                state.firstValidationErrorResource()
            } else {
                state.passingScoreValidationError()
            }
            if (inlineSaveError != null) {
                Text(
                    text = stringResource(inlineSaveError),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.error
                )
            }

            AppButton(
                type = AppButtonType.Primary,
                text = stringResource(Res.string.save_exam),
                onClick = listener::onClickSave,
                state = if (state.isSaving) AppButtonState.Loading else AppButtonState.Enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 16.dp)
            )
                }
            }
        }
    }

    SelectDeaconsYearsSheet(
        isVisible = state.isYearsSheetVisible,
        availableYears = state.availableYears,
        selectedYears = state.selectedYears,
        isLoading = state.isLoadingYears,
        isError = state.isYearsLoadError,
        isLoadingMore = state.isLoadingMoreYears,
        onToggleYear = listener::onToggleYear,
        onDismiss = listener::onDismissYearsSheet,
        onLoadMore = listener::onLoadMoreYears,
        onRetry = listener::onRetryLoadYears
    )

    TopicPickerSheet(
        isVisible = state.isDefaultTopicSheetVisible,
        title = stringResource(Res.string.default_exam_topic),
        topics = state.topics,
        selectedTopic = state.defaultTopic,
        nullOptionLabel = stringResource(Res.string.default_exam_topic_hint),
        onSelectTopic = listener::onSelectDefaultTopic,
        onDismiss = listener::onDismissDefaultTopicSheet
    )

    TopicPickerSheet(
        isVisible = state.isRuleTopicSheetVisible,
        title = stringResource(Res.string.topics),
        topics = state.topics,
        selectedTopic = editingRule?.topic,
        nullOptionLabel = stringResource(Res.string.all_topics),
        onSelectTopic = listener::onSelectRuleTopic,
        onDismiss = listener::onDismissRuleTopicSheet
    )

    LessonPickerSheet(
        isVisible = state.isRuleLessonsSheetVisible,
        title = stringResource(Res.string.lessons),
        lessons = editingRule?.topic?.lessons.orEmpty(),
        selectedLessons = editingRule?.selectedLessons.orEmpty(),
        onToggleLesson = listener::onToggleRuleLesson,
        onSelectAllLessons = listener::onSelectAllRuleLessons,
        onDismiss = listener::onDismissRuleLessonsSheet
    )

    QuestionTypePickerSheet(
        isVisible = state.isRuleTypeSheetVisible,
        selectedType = editingRule?.questionType,
        includeAllOption = true,
        onSelectType = listener::onSelectRuleType,
        onDismiss = listener::onDismissRuleTypeSheet
    )

    DifficultyPickerSheet(
        isVisible = state.isRuleDifficultySheetVisible,
        selectedDifficulty = editingRule?.difficulty,
        includeAllOption = true,
        onSelectDifficulty = listener::onSelectRuleDifficulty,
        onDismiss = listener::onDismissRuleDifficultySheet
    )

    PinBankQuestionSheet(
        isVisible = state.isPinSheetVisible,
        topics = state.topics,
        selectedTopicFilter = state.pinTopicFilter,
        searchQuery = state.pinSearchQuery,
        questions = state.pinBankQuestions,
        pinnedQuestionIds = pinnedIds,
        isLoading = state.isLoadingPinBank,
        isError = state.isPinBankError,
        isLoadingMore = state.isLoadingMorePinBank,
        onSearchQueryChange = listener::onPinSearchQueryChange,
        onSelectTopicFilter = listener::onPinTopicFilterChange,
        onSelectQuestion = listener::onSelectPinQuestion,
        onLoadMore = listener::onLoadMorePinQuestions,
        onRetry = listener::onRetryPinQuestions,
        onDismiss = listener::onDismissPinSheet
    )

    DatePicker(
        showDialog = state.isStartDatePickerVisible,
        selectedDate = state.startDate,
        onDateSelected = listener::onStartDateSelected,
        onDismiss = listener::onDismissStartDate
    )

    TimePickerDialog(
        showDialog = state.isStartTimePickerVisible,
        initialTime = state.startTime,
        onTimeSelected = listener::onStartTimeSelected,
        onDismiss = listener::onDismissStartTime
    )

    DatePicker(
        showDialog = state.isEndDatePickerVisible,
        selectedDate = state.endDate,
        onDateSelected = listener::onEndDateSelected,
        onDismiss = listener::onDismissEndDate
    )

    TimePickerDialog(
        showDialog = state.isEndTimePickerVisible,
        initialTime = state.endTime,
        onTimeSelected = listener::onEndTimeSelected,
        onDismiss = listener::onDismissEndTime
    )

    SelectBlockedUsersSheet(
        isVisible = state.isBlockedUsersSheetVisible,
        searchQuery = state.blockedUserSearchQuery,
        filterByExamLevel = state.filterBlockedUsersByLevel,
        availableUsers = state.availableBlockedUsers,
        selectedUsers = state.blockedUsers,
        isLoading = state.isLoadingBlockedUsers,
        isError = state.isBlockedUsersError,
        isLoadingMore = state.isLoadingMoreBlockedUsers,
        onSearchQueryChange = listener::onBlockedUserSearchQueryChange,
        onToggleFilterByExamLevel = listener::onToggleFilterBlockedUsersByLevel,
        onToggleUser = listener::onToggleBlockedUser,
        onDismiss = listener::onDismissBlockedUsersSheet,
        onLoadMore = listener::onLoadMoreBlockedUsers,
        onRetry = listener::onRetryBlockedUsers
    )

    SelectAttendanceEventsSheet(
        isVisible = state.isAttendanceEventsSheetVisible,
        searchQuery = state.eventSearchQuery,
        availableServices = state.availableServices,
        selectedService = state.selectedServiceFilter,
        isServiceDropdownExpanded = state.isServiceFilterDropdownExpanded,
        fromDate = state.eventFromDateFilter,
        toDate = state.eventToDateFilter,
        availableEvents = state.availableAttendanceEvents,
        selectedEvents = state.selectedAttendanceEvents,
        isLoading = state.isLoadingAttendanceEvents,
        isError = state.isAttendanceEventsError,
        isLoadingMore = state.isLoadingMoreAttendanceEvents,
        onSearchQueryChange = listener::onEventSearchQueryChange,
        onToggleServiceDropdown = listener::onToggleServiceFilterDropdown,
        onDismissServiceDropdown = listener::onDismissServiceFilterDropdown,
        onSelectService = listener::onSelectServiceFilter,
        onClickFromDate = listener::onClickEventFromDate,
        onClearFromDate = listener::onClearEventFromDate,
        onClickToDate = listener::onClickEventToDate,
        onClearToDate = listener::onClearEventToDate,
        onToggleEvent = listener::onToggleAttendanceEvent,
        onDismiss = listener::onDismissAttendanceEventsSheet,
        onLoadMore = listener::onLoadMoreAttendanceEvents,
        onRetry = listener::onRetryAttendanceEvents
    )

    DatePicker(
        showDialog = state.isEventFromDatePickerVisible,
        selectedDate = state.eventFromDateFilter,
        onDateSelected = listener::onEventFromDateSelected,
        onDismiss = listener::onDismissEventFromDatePicker
    )

    DatePicker(
        showDialog = state.isEventToDatePickerVisible,
        selectedDate = state.eventToDateFilter,
        onDateSelected = listener::onEventToDateSelected,
        onDismiss = listener::onDismissEventToDatePicker
    )
}

@Preview
@Composable
private fun AddExamScreenPreview() {
    Theme {
        AddExamContent(
            state = AddExamUiState(
                levelId = 1L,
                levelName = "المستوى الأول"
            ),
            listener = object : AddExamInteractionListener {
                override fun onClickBack() = Unit
                override fun onReload() = Unit
                override fun onTitleChange(title: String) = Unit
                override fun onDescriptionChange(description: String) = Unit
                override fun onExamTypeChange(examType: ExamType) = Unit
                override fun onClickSelectYears() = Unit
                override fun onDismissYearsSheet() = Unit
                override fun onToggleYear(year: LookupResponse) = Unit
                override fun onRemoveYear(year: LookupResponse) = Unit
                override fun onLoadMoreYears() = Unit
                override fun onRetryLoadYears() = Unit
                override fun onClickStartDate() = Unit
                override fun onStartDateSelected(date: LocalDate) = Unit
                override fun onDismissStartDate() = Unit
                override fun onClickStartTime() = Unit
                override fun onStartTimeSelected(time: LocalTime) = Unit
                override fun onDismissStartTime() = Unit
                override fun onClickEndDate() = Unit
                override fun onEndDateSelected(date: LocalDate) = Unit
                override fun onDismissEndDate() = Unit
                override fun onClickEndTime() = Unit
                override fun onEndTimeSelected(time: LocalTime) = Unit
                override fun onDismissEndTime() = Unit
                override fun onClickDefaultTopic() = Unit
                override fun onSelectDefaultTopic(topic: QuestionTopic?) = Unit
                override fun onDismissDefaultTopicSheet() = Unit
                override fun onTotalScoreChange(text: String) = Unit
                override fun onPassingScoreChange(text: String) = Unit
                override fun onShuffleQuestionsChange(shuffle: Boolean) = Unit
                override fun onShowQuestionPointsChange(show: Boolean) = Unit
                override fun onDurationMinutesChange(text: String) = Unit
                override fun onResourceUrlChange(text: String) = Unit
                override fun onResourceLabelChange(text: String) = Unit
                override fun onClickAddBlueprintRule() = Unit
                override fun onClickPinQuestion() = Unit
                override fun onMoveStructureItemUp(localId: Int) = Unit
                override fun onMoveStructureItemDown(localId: Int) = Unit
                override fun onRemoveStructureItem(localId: Int) = Unit
                override fun onRuleCountChange(localId: Int, count: Int) = Unit
                override fun onClickRuleTopic(localId: Int) = Unit
                override fun onSelectRuleTopic(topic: QuestionTopic?) = Unit
                override fun onDismissRuleTopicSheet() = Unit
                override fun onClickRuleLessons(localId: Int) = Unit
                override fun onToggleRuleLesson(lesson: QuestionTopicLesson) = Unit
                override fun onSelectAllRuleLessons() = Unit
                override fun onDismissRuleLessonsSheet() = Unit
                override fun onClickRuleType(localId: Int) = Unit
                override fun onSelectRuleType(type: QuestionType?) = Unit
                override fun onDismissRuleTypeSheet() = Unit
                override fun onClickRuleDifficulty(localId: Int) = Unit
                override fun onSelectRuleDifficulty(difficulty: QuestionDifficulty?) = Unit
                override fun onDismissRuleDifficultySheet() = Unit
                override fun onDismissPinSheet() = Unit
                override fun onPinSearchQueryChange(query: String) = Unit
                override fun onPinTopicFilterChange(topic: QuestionTopic?) = Unit
                override fun onSelectPinQuestion(question: AdminBankQuestionSummary) = Unit
                override fun onLoadMorePinQuestions() = Unit
                override fun onRetryPinQuestions() = Unit
                override fun onClickSelectBlockedUsers() = Unit
                override fun onDismissBlockedUsersSheet() = Unit
                override fun onBlockedUserSearchQueryChange(query: String) = Unit
                override fun onToggleFilterBlockedUsersByLevel() = Unit
                override fun onToggleBlockedUser(user: AdminBlockedUser) = Unit
                override fun onRemoveBlockedUser(user: AdminBlockedUser) = Unit
                override fun onLoadMoreBlockedUsers() = Unit
                override fun onRetryBlockedUsers() = Unit
                override fun onMinAttendancePercentageChange(text: String) = Unit
                override fun onClickSelectAttendanceEvents() = Unit
                override fun onDismissAttendanceEventsSheet() = Unit
                override fun onEventSearchQueryChange(query: String) = Unit
                override fun onToggleServiceFilterDropdown() = Unit
                override fun onDismissServiceFilterDropdown() = Unit
                override fun onSelectServiceFilter(service: ChurchService?) = Unit
                override fun onClickEventFromDate() = Unit
                override fun onEventFromDateSelected(date: LocalDate) = Unit
                override fun onClearEventFromDate() = Unit
                override fun onDismissEventFromDatePicker() = Unit
                override fun onClickEventToDate() = Unit
                override fun onEventToDateSelected(date: LocalDate) = Unit
                override fun onClearEventToDate() = Unit
                override fun onDismissEventToDatePicker() = Unit
                override fun onToggleAttendanceEvent(event: ServiceEventSearchItem) = Unit
                override fun onRemoveAttendanceEvent(event: AdminExamAttendanceEvent) = Unit
                override fun onLoadMoreAttendanceEvents() = Unit
                override fun onRetryAttendanceEvents() = Unit
                override fun onClickSave() = Unit
            }
        )
    }
}
