package com.teEcclesia.materials.presentation.screen.adminMaterialEditor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.audio.AudioControllerState
import com.teEcclesia.designsystem.components.audio.AudioPlayerCard
import com.teEcclesia.designsystem.components.audio.AudioRecordingResult
import com.teEcclesia.designsystem.components.audio.rememberPlatformAudioController
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.copticKeyboard.CopticKeyboard
import com.teEcclesia.designsystem.components.copticKeyboard.CopticKeyboardToggleChip
import com.teEcclesia.designsystem.components.copticKeyboard.DisablePlatformSoftwareKeyboard
import com.teEcclesia.designsystem.components.dialog.DatePicker
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.designsystem.components.dialog.TimePickerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.components.video.VideoPlayerDialog
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.util.formatTime
import com.teEcclesia.designsystem.utils.asString
import com.teEcclesia.designsystem.utils.formatFileSize
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialStatus
import com.teEcclesia.materials.presentation.shared.MaterialCardShimmer
import com.teEcclesia.materials.presentation.shared.MaterialTagBadge
import com.teEcclesia.materials.presentation.shared.MaterialsErrorState
import com.teEcclesia.materials.presentation.shared.toBadgeColor
import com.teEcclesia.materials.presentation.shared.toLabelResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.add_attachment_audio_file
import teecclesia.designsystem.generated.resources.add_attachment_camera
import teecclesia.designsystem.generated.resources.add_attachment_document
import teecclesia.designsystem.generated.resources.add_attachment_gallery
import teecclesia.designsystem.generated.resources.add_attachment_link
import teecclesia.designsystem.generated.resources.add_attachment_pdf
import teecclesia.designsystem.generated.resources.add_attachment_record_audio
import teecclesia.designsystem.generated.resources.add_attachment_video
import teecclesia.designsystem.generated.resources.add_link_dialog_title
import teecclesia.designsystem.generated.resources.archive_material
import teecclesia.designsystem.generated.resources.attachment_title_label
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.delete
import teecclesia.designsystem.generated.resources.delete_material
import teecclesia.designsystem.generated.resources.delete_material_confirm_message
import teecclesia.designsystem.generated.resources.discard_changes
import teecclesia.designsystem.generated.resources.failed_to_load_material_details
import teecclesia.designsystem.generated.resources.last_notification_sent_at
import teecclesia.designsystem.generated.resources.link_title_label
import teecclesia.designsystem.generated.resources.link_url_label
import teecclesia.designsystem.generated.resources.material_attachments_section
import teecclesia.designsystem.generated.resources.material_description_hint
import teecclesia.designsystem.generated.resources.material_description_label
import teecclesia.designsystem.generated.resources.material_editor_create_title
import teecclesia.designsystem.generated.resources.material_editor_edit_title
import teecclesia.designsystem.generated.resources.material_lesson_optional
import teecclesia.designsystem.generated.resources.material_linked_exam_optional
import teecclesia.designsystem.generated.resources.material_target_years_label
import teecclesia.designsystem.generated.resources.material_title_hint
import teecclesia.designsystem.generated.resources.material_title_label
import teecclesia.designsystem.generated.resources.material_topic_optional
import teecclesia.designsystem.generated.resources.move_down
import teecclesia.designsystem.generated.resources.move_up
import teecclesia.designsystem.generated.resources.no_attachments_yet
import teecclesia.designsystem.generated.resources.no_lesson_selected
import teecclesia.designsystem.generated.resources.no_linked_exam
import teecclesia.designsystem.generated.resources.no_topic_selected
import teecclesia.designsystem.generated.resources.notify_students_on_publish
import teecclesia.designsystem.generated.resources.ok
import teecclesia.designsystem.generated.resources.preview_attachment
import teecclesia.designsystem.generated.resources.publish_material
import teecclesia.designsystem.generated.resources.recording_in_progress
import teecclesia.designsystem.generated.resources.retry_upload
import teecclesia.designsystem.generated.resources.save_draft
import teecclesia.designsystem.generated.resources.schedule_publish
import teecclesia.designsystem.generated.resources.send_notification_confirm_message
import teecclesia.designsystem.generated.resources.send_notification_confirm_title
import teecclesia.designsystem.generated.resources.send_notification_now
import teecclesia.designsystem.generated.resources.stay_editing
import teecclesia.designsystem.generated.resources.stop_recording
import teecclesia.designsystem.generated.resources.unarchive_material
import teecclesia.designsystem.generated.resources.unpublish_material
import teecclesia.designsystem.generated.resources.unsaved_changes_message
import teecclesia.designsystem.generated.resources.unsaved_changes_title
import teecclesia.designsystem.generated.resources.uploading_attachment_progress
import teecclesia.designsystem.generated.resources.video_size_recommendation_hint

@Composable
fun AdminMaterialEditorScreen(
    levelId: Long,
    levelName: String,
    materialId: Long?,
    viewModel: AdminMaterialEditorViewModel = koinViewModel(
        parameters = { parametersOf(levelId, levelName, materialId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val audioController = rememberPlatformAudioController()
    val audioState by audioController.state.collectAsStateWithLifecycle()

    DisposableEffect(audioController) {
        onDispose { audioController.release() }
    }

    AdminMaterialEditorContent(
        state = state,
        audioState = audioState,
        listener = viewModel,
        onStartAudioRecording = {
            audioController.startRecording(
                maxDurationSeconds = 1800,
                onCompleted = viewModel::onAudioRecordingCompleted,
                onError = viewModel::onAudioRecordingError
            )
        },
        onStopAudioRecording = audioController::stopRecording,
        onToggleExistingAudio = { attachment ->
            val key = "editor_existing_${attachment.id}"
            val localPath = attachment.localOfflinePath
            if (localPath != null) {
                audioController.togglePlayFile(key, localPath, {})
            } else {
                attachment.fileUrl?.let { url ->
                    audioController.togglePlayUrl(key, url, {})
                }
            }
        },
        onToggleStagedAudio = { staged ->
            val key = "editor_staged_${staged.localId}"
            staged.fileBytes?.let { bytes ->
                audioController.togglePlayBytes(key, bytes, {})
            }
        },
        onSeekAudio = audioController::seekTo,
        onCycleAudioSpeed = {
            val nextSpeed = when (audioState.playbackSpeed) {
                1f -> 1.25f
                1.25f -> 1.5f
                else -> 1f
            }
            audioController.setPlaybackSpeed(nextSpeed)
        }
    )

    ImageViewerDialog(
        isVisible = state.isPreviewImageVisible,
        model = state.previewImageModel,
        onDismiss = viewModel::onDismissPreviewImage
    )

    PdfViewerDialog(
        isVisible = state.isPreviewPdfVisible,
        pdf = state.previewPdfBytes,
        onDismiss = viewModel::onDismissPreviewPdf,
        isLoading = state.isPreviewPdfLoading,
        isError = false,
        onRetry = {}
    )

    VideoPlayerDialog(
        isVisible = state.isPreviewVideoVisible,
        source = state.previewVideoSource,
        title = state.previewVideoTitle,
        isLoading = false,
        isError = false,
        onRetry = {},
        onDismiss = viewModel::onDismissPreviewVideo
    )
}

@Composable
private fun AdminMaterialEditorContent(
    state: AdminMaterialEditorUiState,
    audioState: AudioControllerState,
    listener: AdminMaterialEditorInteractionListener,
    onStartAudioRecording: () -> Unit,
    onStopAudioRecording: () -> Unit,
    onToggleExistingAudio: (MaterialAttachment) -> Unit,
    onToggleStagedAudio: (StagedAttachment) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onCycleAudioSpeed: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val titleRes = if (state.materialId == null) {
        Res.string.material_editor_create_title
    } else {
        Res.string.material_editor_edit_title
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        ScreenHeader(
            title = stringResource(titleRes),
            onClickBack = listener::onClickBack,
            trailingContent = {
                CopticKeyboardToggleChip(
                    isActive = state.isCopticKeyboardEnabled,
                    onClick = {
                        if (!state.isCopticKeyboardEnabled) {
                            keyboardController?.hide()
                        }
                        listener.onToggleCopticKeyboard()
                    }
                )
            }
        )

        when {
            state.isLoading -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(4) { MaterialCardShimmer() }
                }
            }

            state.isError -> {
                MaterialsErrorState(
                    message = stringResource(Res.string.failed_to_load_material_details),
                    onRetry = listener::onReload,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                DisablePlatformSoftwareKeyboard(disabled = state.isCopticKeyboardEnabled) {
                    EditorFormBody(
                        state = state,
                        audioState = audioState,
                        listener = listener,
                        onStartAudioRecording = onStartAudioRecording,
                        onStopAudioRecording = onStopAudioRecording,
                        onToggleExistingAudio = onToggleExistingAudio,
                        onToggleStagedAudio = onToggleStagedAudio,
                        onSeekAudio = onSeekAudio,
                        onCycleAudioSpeed = onCycleAudioSpeed,
                        modifier = Modifier.weight(1f)
                    )
                }

                AnimatedVisibility(
                    visible = state.isCopticKeyboardEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    CopticKeyboard(
                        onCharacterInput = { ch ->
                            listener.onDescriptionChange(state.description + ch)
                        },
                        onBackspace = {
                            if (state.description.isNotEmpty()) {
                                listener.onDescriptionChange(state.description.dropLast(1))
                            }
                        },
                        onSwitchToSystemKeyboard = {
                            listener.onToggleCopticKeyboard()
                            keyboardController?.show()
                        },
                        onDone = {
                            listener.onToggleCopticKeyboard()
                            focusManager.clearFocus()
                        },
                        supportsNewLine = true
                    )
                }
            }
        }
    }

    if (state.isLinkDialogVisible) {
        Dialog(onDismissRequest = listener::onDismissAddLinkDialog) {
            AddLinkDialogContent(
                titleInput = state.linkTitleInput,
                urlInput = state.linkUrlInput,
                onTitleChange = listener::onLinkTitleChange,
                onUrlChange = listener::onLinkUrlChange,
                onConfirm = listener::onConfirmAddLink,
                onDismiss = listener::onDismissAddLinkDialog
            )
        }
    }

    if (state.isDeleteConfirmVisible) {
        Dialog(onDismissRequest = listener::onDismissDelete) {
            DeleteMaterialDialogContent(
                onConfirm = listener::onConfirmDelete,
                onDismiss = listener::onDismissDelete
            )
        }
    }

    if (state.showUnsavedChangesDialog) {
        Dialog(onDismissRequest = listener::onDismissUnsavedChanges) {
            UnsavedChangesDialogContent(
                onDiscard = listener::onConfirmDiscardChanges,
                onStay = listener::onDismissUnsavedChanges
            )
        }
    }

    if (state.showNotifyConfirmDialog) {
        Dialog(onDismissRequest = listener::onDismissNotifyStudents) {
            NotifyStudentsDialogContent(
                lastSentFormatted = state.notificationSentAt?.format(),
                onConfirm = listener::onConfirmNotifyStudents,
                onDismiss = listener::onDismissNotifyStudents
            )
        }
    }

    DatePicker(
        showDialog = state.isScheduleDateDialogVisible,
        selectedDate = state.pendingScheduleDate,
        onDateSelected = listener::onScheduleDateSelected,
        onDismiss = listener::onDismissScheduleDateDialog
    )

    TimePickerDialog(
        showDialog = state.isScheduleTimeDialogVisible,
        initialTime = state.pendingScheduleTime,
        onTimeSelected = listener::onScheduleTimeSelected,
        onDismiss = listener::onDismissScheduleTimeDialog
    )

    BottomSheet(isVisible = state.isTopicSheetVisible, onDismiss = listener::onDismissTopicSheet) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.material_topic_optional),
                style = Theme.typography.titleLarge,
                color = Theme.colorScheme.onBackground
            )
            LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item(key = "none_topic") {
                    PickerRow(label = stringResource(Res.string.no_topic_selected), isSelected = state.selectedTopic == null) {
                        listener.onSelectTopic(null)
                    }
                }
                items(items = state.topics, key = { it.id }) { topic ->
                    PickerRow(label = topic.name, isSelected = state.selectedTopic?.id == topic.id) {
                        listener.onSelectTopic(topic)
                    }
                }
            }
        }
    }

    BottomSheet(isVisible = state.isLessonSheetVisible, onDismiss = listener::onDismissLessonSheet) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.material_lesson_optional),
                style = Theme.typography.titleLarge,
                color = Theme.colorScheme.onBackground
            )
            LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item(key = "none_lesson") {
                    PickerRow(label = stringResource(Res.string.no_lesson_selected), isSelected = state.selectedLesson == null) {
                        listener.onSelectLesson(null)
                    }
                }
                items(items = state.selectedTopic?.lessons.orEmpty(), key = { it.id }) { lesson ->
                    PickerRow(label = lesson.title ?: "#${lesson.lessonNumber}", isSelected = state.selectedLesson?.id == lesson.id) {
                        listener.onSelectLesson(lesson)
                    }
                }
            }
        }
    }

    BottomSheet(isVisible = state.isExamSheetVisible, onDismiss = listener::onDismissExamSheet) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.material_linked_exam_optional),
                style = Theme.typography.titleLarge,
                color = Theme.colorScheme.onBackground
            )
            LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item(key = "none_exam") {
                    PickerRow(label = stringResource(Res.string.no_linked_exam), isSelected = state.selectedExam == null) {
                        listener.onSelectExam(null)
                    }
                }
                items(items = state.availableExams, key = { it.id }) { exam ->
                    PickerRow(label = exam.title, isSelected = state.selectedExam?.id == exam.id) {
                        listener.onSelectExam(exam)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorFormBody(
    state: AdminMaterialEditorUiState,
    audioState: AudioControllerState,
    listener: AdminMaterialEditorInteractionListener,
    onStartAudioRecording: () -> Unit,
    onStopAudioRecording: () -> Unit,
    onToggleExistingAudio: (MaterialAttachment) -> Unit,
    onToggleStagedAudio: (StagedAttachment) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onCycleAudioSpeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val isUploadingBatch = state.uploadProgressTotal > 0
    val totalAttachmentsCount = state.attachments.size + state.stagedAttachments.size
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "status_badge") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.levelName,
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
                MaterialTagBadge(
                    text = stringResource(state.status.toLabelResource()),
                    color = state.status.toBadgeColor(Theme.colorScheme)
                )
            }
        }

        item(key = "title_field") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(Res.string.material_title_label),
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground
                )
                CustomTextField(
                    value = state.title,
                    onValueChange = listener::onTitleChange,
                    labelText = stringResource(Res.string.material_title_hint),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item(key = "description_field") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(Res.string.material_description_label),
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground
                )
                CustomTextField(
                    value = state.description,
                    onValueChange = listener::onDescriptionChange,
                    labelText = stringResource(Res.string.material_description_hint),
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item(key = "target_years") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.material_target_years_label),
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = state.availableYears, key = { it.id }) { year ->
                        FilterChip(
                            selected = year.id in state.selectedYearIds,
                            onClick = { listener.onToggleYear(year.id) },
                            label = {
                                Text(
                                    text = year.name,
                                    style = Theme.typography.labelMedium,
                                    color = Theme.colorScheme.onBackground
                                )
                            }
                        )
                    }
                }
            }
        }

        item(key = "pickers") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PickerRow(
                    label = "${stringResource(Res.string.material_topic_optional)}: ${state.selectedTopic?.name ?: stringResource(Res.string.no_topic_selected)}",
                    isSelected = state.selectedTopic != null,
                    onClick = listener::onClickSelectTopic
                )
                if (state.selectedTopic != null && state.selectedTopic.lessons.isNotEmpty()) {
                    PickerRow(
                        label = "${stringResource(Res.string.material_lesson_optional)}: ${state.selectedLesson?.let { it.title ?: "#${it.lessonNumber}" } ?: stringResource(Res.string.no_lesson_selected)}",
                        isSelected = state.selectedLesson != null,
                        onClick = listener::onClickSelectLesson
                    )
                }
                PickerRow(
                    label = "${stringResource(Res.string.material_linked_exam_optional)}: ${state.selectedExam?.title ?: stringResource(Res.string.no_linked_exam)}",
                    isSelected = state.selectedExam != null,
                    onClick = listener::onClickSelectExam
                )
            }
        }

        item(key = "toggles") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.notify_students_on_publish),
                        style = Theme.typography.bodyLarge,
                        color = Theme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = state.notifyStudents, onCheckedChange = listener::onToggleNotifyStudents)
                }
            }
        }

        item(key = "attachments_header") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.material_attachments_section, totalAttachmentsCount),
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(Res.string.video_size_recommendation_hint),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )

                if (audioState.isRecording) {
                    AppButton(
                        type = AppButtonType.Primary,
                        size = AppButtonSize.Small,
                        text = "${stringResource(Res.string.stop_recording)} (${stringResource(Res.string.recording_in_progress, formatTime(audioState.recordingElapsedSeconds))})",
                        onClick = onStopAudioRecording,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_gallery),
                        state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = listener::onPickImageGallery
                    )
                    if (state.isCameraSupported) {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.add_attachment_camera),
                            state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                            onClick = listener::onPickImageCamera
                        )
                    }
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_record_audio),
                        state = if (isUploadingBatch || audioState.isRecording) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = onStartAudioRecording
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_audio_file),
                        state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = listener::onPickAudioFile
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_pdf),
                        state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = listener::onPickPdf
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_document),
                        state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = listener::onPickDocument
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_video),
                        state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = listener::onPickVideo
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.add_attachment_link),
                        state = if (isUploadingBatch) AppButtonState.Disabled else AppButtonState.Enabled,
                        onClick = listener::onOpenAddLinkDialog
                    )
                }
            }
        }

        if (state.attachments.isEmpty() && state.stagedAttachments.isEmpty()) {
            item(key = "no_attachments") {
                Text(
                    text = stringResource(Res.string.no_attachments_yet),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(items = state.attachments, key = { "existing_${it.id}" }) { attachment ->
                val index = state.attachments.indexOf(attachment)
                EditorAttachmentRow(
                    attachment = attachment,
                    editableTitle = state.editableExistingTitles[attachment.id] ?: attachment.title,
                    audioState = audioState,
                    canMoveUp = index > 0,
                    canMoveDown = index < state.attachments.lastIndex,
                    onTitleChange = { listener.onExistingAttachmentTitleChange(attachment.id, it) },
                    onPreview = {
                        if (attachment.attachmentType == MaterialAttachmentType.LINK) {
                            attachment.externalUrl?.let { url -> runCatching { uriHandler.openUri(url) } }
                        } else {
                            listener.onPreviewExistingAttachment(attachment)
                        }
                    },
                    onToggleAudioPlay = { onToggleExistingAudio(attachment) },
                    onSeekAudio = onSeekAudio,
                    onCycleAudioSpeed = onCycleAudioSpeed,
                    onMoveUp = { listener.onMoveAttachmentUp(attachment) },
                    onMoveDown = { listener.onMoveAttachmentDown(attachment) },
                    onDelete = { listener.onDeleteAttachment(attachment) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(items = state.stagedAttachments, key = { it.localId }) { staged ->
                StagedAttachmentRow(
                    staged = staged,
                    audioState = audioState,
                    onTitleChange = { listener.onStagedAttachmentTitleChange(staged.localId, it) },
                    onPreview = {
                        if (staged.attachmentType == MaterialAttachmentType.LINK) {
                            staged.externalUrl?.let { url -> runCatching { uriHandler.openUri(url) } }
                        } else {
                            listener.onPreviewStagedAttachment(staged)
                        }
                    },
                    onToggleAudioPlay = { onToggleStagedAudio(staged) },
                    onSeekAudio = onSeekAudio,
                    onCycleAudioSpeed = onCycleAudioSpeed,
                    onRetry = { listener.onRetryStagedUpload(staged.localId) },
                    onRemove = { listener.onRemoveStagedAttachment(staged.localId) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        if (isUploadingBatch) {
            item(key = "upload_progress") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(
                            Res.string.uploading_attachment_progress,
                            state.uploadProgressCurrent,
                            state.uploadProgressTotal
                        ),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = {
                            (state.uploadProgressCurrent.toFloat() / state.uploadProgressTotal.toFloat()).coerceIn(0f, 1f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item(key = "actions") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Large,
                        text = stringResource(Res.string.save_draft),
                        state = if (state.isSaving) AppButtonState.Loading else AppButtonState.Enabled,
                        onClick = listener::onSaveDraft,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.status != MaterialStatus.PUBLISHED) {
                        AppButton(
                            type = AppButtonType.Primary,
                            size = AppButtonSize.Large,
                            text = stringResource(Res.string.publish_material),
                            state = if (state.isPublishing) AppButtonState.Loading else AppButtonState.Enabled,
                            onClick = listener::onPublish,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.status == MaterialStatus.DRAFT || state.status == MaterialStatus.SCHEDULED) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Large,
                        text = stringResource(Res.string.schedule_publish),
                        onClick = listener::onClickSchedule,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (state.materialId != null) {
                    if (state.status == MaterialStatus.PUBLISHED) {
                        AppButton(
                            type = AppButtonType.Primary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.send_notification_now),
                            state = if (state.isSendingNotification) AppButtonState.Loading else AppButtonState.Enabled,
                            onClick = listener::onRequestNotifyStudents,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.status == MaterialStatus.PUBLISHED || state.status == MaterialStatus.SCHEDULED) {
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.unpublish_material),
                                onClick = listener::onUnpublish,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (state.status != MaterialStatus.ARCHIVED) {
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.archive_material),
                                onClick = listener::onArchive,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            AppButton(
                                type = AppButtonType.Secondary,
                                size = AppButtonSize.Small,
                                text = stringResource(Res.string.unarchive_material),
                                onClick = listener::onUnarchive,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.delete_material),
                        onClick = listener::onRequestDelete,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorAttachmentRow(
    attachment: MaterialAttachment,
    editableTitle: String,
    audioState: AudioControllerState,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onTitleChange: (String) -> Unit,
    onPreview: () -> Unit,
    onToggleAudioPlay: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onCycleAudioSpeed: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomTextField(
                value = editableTitle,
                onValueChange = onTitleChange,
                labelText = stringResource(Res.string.attachment_title_label),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            MaterialTagBadge(
                text = stringResource(attachment.attachmentType.toLabelResource()),
                color = attachment.attachmentType.toBadgeColor(Theme.colorScheme)
            )
        }
        val sizeStr = formatFileSize(attachment.fileSizeBytes)
        if (sizeStr.isNotBlank()) {
            Text(text = sizeStr, style = Theme.typography.bodySmall, color = Theme.colorScheme.onSurfaceVariant)
        }
        if (attachment.attachmentType == MaterialAttachmentType.AUDIO) {
            AudioPlayerCard(
                audioKey = "editor_existing_${attachment.id}",
                durationSeconds = attachment.durationSeconds ?: 0,
                audioState = audioState,
                onTogglePlay = onToggleAudioPlay,
                onSeek = onSeekAudio,
                onCycleSpeed = onCycleAudioSpeed
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (attachment.attachmentType != MaterialAttachmentType.AUDIO &&
                attachment.attachmentType != MaterialAttachmentType.DOCUMENT
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.preview_attachment),
                    onClick = onPreview
                )
            }
            if (canMoveUp) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.move_up),
                    onClick = onMoveUp
                )
            }
            if (canMoveDown) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.move_down),
                    onClick = onMoveDown
                )
            }
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.delete),
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun StagedAttachmentRow(
    staged: StagedAttachment,
    audioState: AudioControllerState,
    onTitleChange: (String) -> Unit,
    onPreview: () -> Unit,
    onToggleAudioPlay: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onCycleAudioSpeed: () -> Unit,
    onRetry: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (staged.uploadError != null) {
        Theme.colorScheme.error
    } else {
        Theme.colorScheme.primary.copy(alpha = 0.45f)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomTextField(
                value = staged.title,
                onValueChange = onTitleChange,
                labelText = stringResource(Res.string.attachment_title_label),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            MaterialTagBadge(
                text = stringResource(staged.attachmentType.toLabelResource()),
                color = staged.attachmentType.toBadgeColor(Theme.colorScheme)
            )
        }
        val sizeStr = formatFileSize(staged.fileBytes?.size?.toLong() ?: 0L)
        if (sizeStr.isNotBlank()) {
            Text(text = sizeStr, style = Theme.typography.bodySmall, color = Theme.colorScheme.onSurfaceVariant)
        }
        staged.uploadError?.let { errorMsg ->
            Text(
                text = errorMsg.asString(),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.error
            )
        }
        if (staged.attachmentType == MaterialAttachmentType.AUDIO) {
            AudioPlayerCard(
                audioKey = "editor_staged_${staged.localId}",
                durationSeconds = staged.durationSeconds ?: 0,
                audioState = audioState,
                onTogglePlay = onToggleAudioPlay,
                onSeek = onSeekAudio,
                onCycleSpeed = onCycleAudioSpeed
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (staged.attachmentType != MaterialAttachmentType.AUDIO &&
                staged.attachmentType != MaterialAttachmentType.DOCUMENT
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.preview_attachment),
                    onClick = onPreview
                )
            }
            if (staged.uploadError != null) {
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.retry_upload),
                    onClick = onRetry
                )
            }
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.delete),
                onClick = onRemove
            )
        }
    }
}

@Composable
private fun PickerRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) Theme.colorScheme.primary.copy(alpha = 0.08f)
                else Theme.colorScheme.surface
            )
            .border(
                1.dp,
                if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(text = label, style = Theme.typography.bodyMedium, color = Theme.colorScheme.onBackground)
    }
}

@Composable
private fun AddLinkDialogContent(
    titleInput: String,
    urlInput: String,
    onTitleChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.add_link_dialog_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )
        CustomTextField(
            value = titleInput,
            onValueChange = onTitleChange,
            labelText = stringResource(Res.string.link_title_label),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        CustomTextField(
            value = urlInput,
            onValueChange = onUrlChange,
            labelText = stringResource(Res.string.link_url_label),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.ok),
                onClick = onConfirm,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DeleteMaterialDialogContent(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.delete_material),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )
        Text(
            text = stringResource(Res.string.delete_material_confirm_message),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.delete),
                onClick = onConfirm,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun UnsavedChangesDialogContent(
    onDiscard: () -> Unit,
    onStay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.unsaved_changes_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )
        Text(
            text = stringResource(Res.string.unsaved_changes_message),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.stay_editing),
                onClick = onStay,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.discard_changes),
                onClick = onDiscard,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NotifyStudentsDialogContent(
    lastSentFormatted: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.send_notification_confirm_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )
        Text(
            text = stringResource(Res.string.send_notification_confirm_message),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant
        )
        lastSentFormatted?.let { sent ->
            Text(
                text = stringResource(Res.string.last_notification_sent_at, sent),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.primary
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.ok),
                onClick = onConfirm,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun UnsavedChangesDialogContentPreview() {
    Theme {
        UnsavedChangesDialogContent(onDiscard = {}, onStay = {})
    }
}

@Preview
@Composable
private fun NotifyStudentsDialogContentPreview() {
    Theme {
        NotifyStudentsDialogContent(lastSentFormatted = "2026-12-12 10:00", onConfirm = {}, onDismiss = {})
    }
}

@Preview
@Composable
private fun AddLinkDialogContentPreview() {
    Theme {
        AddLinkDialogContent(
            titleInput = "YouTube Video",
            urlInput = "https://youtube.com",
            onTitleChange = {},
            onUrlChange = {},
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun DeleteMaterialDialogContentPreview() {
    Theme {
        DeleteMaterialDialogContent(onConfirm = {}, onDismiss = {})
    }
}

@Preview
@Composable
private fun AdminMaterialEditorContentPreview() {
    Theme {
        AdminMaterialEditorContent(
            state = AdminMaterialEditorUiState(
                levelId = 1L,
                levelName = "Level 1",
                title = "Hymns Intro",
                pendingScheduleDate = LocalDate(2026, 1, 1),
                pendingScheduleTime = LocalTime(9, 0)
            ),
            audioState = AudioControllerState(),
            listener = object : AdminMaterialEditorInteractionListener {
                override fun onClickBack() = Unit
                override fun onReload() = Unit
                override fun onTitleChange(value: String) = Unit
                override fun onDescriptionChange(value: String) = Unit
                override fun onToggleCopticKeyboard() = Unit
                override fun onToggleYear(yearId: Long) = Unit
                override fun onToggleNotifyStudents(notify: Boolean) = Unit
                override fun onRequestNotifyStudents() = Unit
                override fun onConfirmNotifyStudents() = Unit
                override fun onDismissNotifyStudents() = Unit
                override fun onConfirmDiscardChanges() = Unit
                override fun onDismissUnsavedChanges() = Unit
                override fun onClickSelectTopic() = Unit
                override fun onSelectTopic(topic: QuestionTopic?) = Unit
                override fun onDismissTopicSheet() = Unit
                override fun onClickSelectLesson() = Unit
                override fun onSelectLesson(lesson: QuestionTopicLesson?) = Unit
                override fun onDismissLessonSheet() = Unit
                override fun onClickSelectExam() = Unit
                override fun onSelectExam(exam: AdminExamSummary?) = Unit
                override fun onDismissExamSheet() = Unit
                override fun onSaveDraft() = Unit
                override fun onPublish() = Unit
                override fun onClickSchedule() = Unit
                override fun onScheduleDateSelected(date: LocalDate) = Unit
                override fun onDismissScheduleDateDialog() = Unit
                override fun onScheduleTimeSelected(time: LocalTime) = Unit
                override fun onDismissScheduleTimeDialog() = Unit
                override fun onUnpublish() = Unit
                override fun onArchive() = Unit
                override fun onUnarchive() = Unit
                override fun onRequestDelete() = Unit
                override fun onConfirmDelete() = Unit
                override fun onDismissDelete() = Unit
                override fun onPickImageGallery() = Unit
                override fun onPickImageCamera() = Unit
                override fun onPickAudioFile() = Unit
                override fun onPickPdf() = Unit
                override fun onPickDocument() = Unit
                override fun onPickVideo() = Unit
                override fun onAudioRecordingCompleted(result: AudioRecordingResult) = Unit
                override fun onAudioRecordingError(throwable: Throwable) = Unit
                override fun onOpenAddLinkDialog() = Unit
                override fun onDismissAddLinkDialog() = Unit
                override fun onLinkTitleChange(value: String) = Unit
                override fun onLinkUrlChange(value: String) = Unit
                override fun onConfirmAddLink() = Unit
                override fun onMoveAttachmentUp(attachment: MaterialAttachment) = Unit
                override fun onMoveAttachmentDown(attachment: MaterialAttachment) = Unit
                override fun onDeleteAttachment(attachment: MaterialAttachment) = Unit
                override fun onExistingAttachmentTitleChange(attachmentId: Long, title: String) = Unit
                override fun onStagedAttachmentTitleChange(localId: String, title: String) = Unit
                override fun onRemoveStagedAttachment(localId: String) = Unit
                override fun onRetryStagedUpload(localId: String) = Unit
                override fun onPreviewExistingAttachment(attachment: MaterialAttachment) = Unit
                override fun onPreviewStagedAttachment(attachment: StagedAttachment) = Unit
                override fun onDismissPreviewImage() = Unit
                override fun onDismissPreviewPdf() = Unit
                override fun onDismissPreviewVideo() = Unit
            },
            onStartAudioRecording = {},
            onStopAudioRecording = {},
            onToggleExistingAudio = {},
            onToggleStagedAudio = {},
            onSeekAudio = {},
            onCycleAudioSpeed = {}
        )
    }
}
