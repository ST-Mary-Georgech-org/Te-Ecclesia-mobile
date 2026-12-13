package com.teEcclesia.materials.presentation.screen.materialDetails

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.teEcclesia.designsystem.components.audio.AudioControllerState
import com.teEcclesia.designsystem.components.audio.AudioPlayerCard
import com.teEcclesia.designsystem.components.audio.rememberPlatformAudioController
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.video.VideoPlayerDialog
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.formatFileSize
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.materials.domain.model.LinkedExamInfo
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialLinkProvider
import com.teEcclesia.materials.domain.model.StudentMaterialDetails
import com.teEcclesia.materials.presentation.shared.MaterialCardShimmer
import com.teEcclesia.materials.presentation.shared.MaterialTagBadge
import com.teEcclesia.materials.presentation.shared.MaterialsErrorState
import com.teEcclesia.materials.presentation.shared.toBadgeColor
import com.teEcclesia.materials.presentation.shared.toBrandColor
import com.teEcclesia.materials.presentation.shared.toLabelResource
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.back_to_study
import teecclesia.designsystem.generated.resources.bookmark_material
import teecclesia.designsystem.generated.resources.bookmarked_material
import teecclesia.designsystem.generated.resources.continue_exam
import teecclesia.designsystem.generated.resources.copy_link
import teecclesia.designsystem.generated.resources.exam_already_completed
import teecclesia.designsystem.generated.resources.exam_blocked_status
import teecclesia.designsystem.generated.resources.exam_direct_grade_status
import teecclesia.designsystem.generated.resources.exam_missed_status
import teecclesia.designsystem.generated.resources.exam_upcoming_status
import teecclesia.designsystem.generated.resources.failed_to_load_material_details
import teecclesia.designsystem.generated.resources.linked_exam_label
import teecclesia.designsystem.generated.resources.mark_as_studied
import teecclesia.designsystem.generated.resources.marked_as_studied
import teecclesia.designsystem.generated.resources.offline_mode_banner
import teecclesia.designsystem.generated.resources.offline_ready_badge
import teecclesia.designsystem.generated.resources.open_link
import teecclesia.designsystem.generated.resources.save_to_device
import teecclesia.designsystem.generated.resources.start_exam_action
import teecclesia.designsystem.generated.resources.start_exam_confirm_message
import teecclesia.designsystem.generated.resources.start_exam_confirm_title
import teecclesia.designsystem.generated.resources.start_exam_not_studied_warning
import teecclesia.designsystem.generated.resources.start_linked_exam
import teecclesia.designsystem.generated.resources.view_exam_result

@Composable
fun MaterialDetailsScreen(
    materialId: Long,
    materialTitle: String,
    viewModel: MaterialDetailsViewModel = koinViewModel(
        parameters = { parametersOf(materialId, materialTitle) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val audioController = rememberPlatformAudioController()
    val audioState by audioController.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    DisposableEffect(audioController) {
        onDispose { audioController.release() }
    }

    MaterialDetailsContent(
        state = state,
        audioState = audioState,
        listener = viewModel,
        onToggleAudioPlay = { attachment ->
            val audioKey = "material_audio_${attachment.id}"
            val localPath = attachment.localOfflinePath
            if (localPath != null) {
                audioController.togglePlayFile(
                    key = audioKey,
                    filePath = localPath,
                    onError = viewModel::showAudioOpenError
                )
            } else {
                scope.launch {
                    val cachedPath = viewModel.cacheAudioOffline(attachment)
                    if (cachedPath != null) {
                        audioController.togglePlayFile(
                            key = audioKey,
                            filePath = cachedPath,
                            onError = viewModel::showAudioOpenError
                        )
                    } else {
                        attachment.fileUrl?.let { url ->
                            audioController.togglePlayUrl(
                                key = audioKey,
                                url = url,
                                onError = viewModel::showAudioOpenError
                            )
                        }
                    }
                }
            }
        },
        onOpenExternalLink = { attachment ->
            viewModel.onClickExternalLink(attachment)
            attachment.externalUrl?.let { url ->
                runCatching { uriHandler.openUri(url) }
            }
        },
        onCopyExternalLink = { attachment ->
            attachment.externalUrl?.let { url ->
                clipboardManager.setText(AnnotatedString(url))
                viewModel.onCopyLink(attachment)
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

    if (state.showStartExamConfirmDialog) {
        Dialog(onDismissRequest = viewModel::onDismissStartExamDialog) {
            StartLinkedExamDialogContent(
                isStudied = state.details?.studied == true,
                onConfirm = viewModel::onConfirmStartLinkedExam,
                onDismiss = viewModel::onDismissStartExamDialog
            )
        }
    }

    PdfViewerDialog(
        isVisible = state.isPdfViewerVisible,
        pdf = state.pdfViewerBytes,
        onDismiss = viewModel::onDismissPdfViewer,
        isLoading = state.isPdfLoading,
        isError = state.isPdfError,
        onRetry = viewModel::onRetryPdfViewer
    )

    ImageViewerDialog(
        isVisible = state.isImageViewerVisible,
        model = state.imageViewerModel,
        onDismiss = viewModel::onDismissImageViewer
    )

    VideoPlayerDialog(
        isVisible = state.isVideoViewerVisible,
        source = state.videoViewerSource,
        title = state.videoViewerTitle,
        isLoading = state.isVideoLoading,
        isError = state.isVideoError,
        onRetry = viewModel::onRetryVideoViewer,
        onDismiss = viewModel::onDismissVideoViewer
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaterialDetailsContent(
    state: MaterialDetailsUiState,
    audioState: AudioControllerState,
    listener: MaterialDetailsInteractionListener,
    onToggleAudioPlay: (MaterialAttachment) -> Unit,
    onOpenExternalLink: (MaterialAttachment) -> Unit,
    onCopyExternalLink: (MaterialAttachment) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onCycleAudioSpeed: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = state.details?.title ?: state.initialTitle,
            onClickBack = listener::onClickBack
        )

        if (state.isOfflineMode && state.details != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.tertiary.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.offline_mode_banner),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }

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

            state.isError || state.details == null -> {
                MaterialsErrorState(
                    message = stringResource(Res.string.failed_to_load_material_details),
                    onRetry = listener::onRetry,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                val details = state.details
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "header_info") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Theme.colorScheme.surface)
                                .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = details.title,
                                style = Theme.typography.titleLarge,
                                color = Theme.colorScheme.onBackground
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MaterialTagBadge(
                                    text = details.levelName,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                                details.topicName?.let {
                                    MaterialTagBadge(text = it, color = Theme.colorScheme.primary)
                                }
                                details.lessonName?.let {
                                    MaterialTagBadge(text = it, color = Theme.colorScheme.secondary)
                                }
                            }

                            details.description?.takeIf { it.isNotBlank() }?.let { desc ->
                                Text(
                                    text = desc,
                                    style = Theme.typography.bodyLarge,
                                    color = Theme.colorScheme.onBackground
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppButton(
                                    type = if (details.studied) AppButtonType.Primary else AppButtonType.Secondary,
                                    size = AppButtonSize.Small,
                                    text = stringResource(
                                        if (details.studied) Res.string.marked_as_studied else Res.string.mark_as_studied
                                    ),
                                    state = if (state.isTogglingStudied) AppButtonState.Loading else AppButtonState.Enabled,
                                    onClick = listener::onToggleStudied,
                                    modifier = Modifier.weight(1f)
                                )
                                AppButton(
                                    type = if (details.bookmarked) AppButtonType.Primary else AppButtonType.Secondary,
                                    size = AppButtonSize.Small,
                                    text = stringResource(
                                        if (details.bookmarked) Res.string.bookmarked_material else Res.string.bookmark_material
                                    ),
                                    state = if (state.isTogglingBookmark) AppButtonState.Loading else AppButtonState.Enabled,
                                    onClick = listener::onToggleBookmark,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    items(items = details.attachments, key = { it.id }) { attachment ->
                        AttachmentDetailItem(
                            attachment = attachment,
                            isBusy = attachment.id in state.busyAttachmentIds,
                            audioState = audioState,
                            onOpen = { listener.onOpenAttachment(attachment) },
                            onSave = { listener.onSaveAttachment(attachment) },
                            onToggleAudioPlay = { onToggleAudioPlay(attachment) },
                            onSeekAudio = onSeekAudio,
                            onCycleAudioSpeed = onCycleAudioSpeed,
                            onOpenLink = { onOpenExternalLink(attachment) },
                            onCopyLink = { onCopyExternalLink(attachment) }
                        )
                    }

                    val linkedExam = details.linkedExam
                    if (linkedExam != null) {
                        item(key = "linked_exam") {
                            LinkedExamBottomCard(
                                linkedExam = linkedExam,
                                onStartOrContinue = listener::onRequestStartLinkedExam,
                                onViewResult = listener::onClickViewLinkedExamResult
                            )
                        }
                    } else if (details.linkedExamId != null && details.linkedExamTitle != null) {
                        item(key = "linked_exam_fallback") {
                            LinkedExamBottomCard(
                                linkedExam = LinkedExamInfo(
                                    id = details.linkedExamId!!,
                                    title = details.linkedExamTitle!!,
                                    examType = ExamType.ONLINE,
                                    status = null,
                                    hasInProgressAttempt = false,
                                    canViewDetailedReview = false,
                                    startAt = null,
                                    endAt = null,
                                    totalScore = null,
                                    studentScore = null
                                ),
                                onStartOrContinue = listener::onRequestStartLinkedExam,
                                onViewResult = listener::onClickViewLinkedExamResult
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttachmentDetailItem(
    attachment: MaterialAttachment,
    isBusy: Boolean,
    audioState: AudioControllerState,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onToggleAudioPlay: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onCycleAudioSpeed: () -> Unit,
    onOpenLink: () -> Unit,
    onCopyLink: () -> Unit
) {
    when (attachment.attachmentType) {
        MaterialAttachmentType.AUDIO -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AudioPlayerCard(
                    audioKey = "material_audio_${attachment.id}",
                    durationSeconds = attachment.durationSeconds ?: 0,
                    audioState = audioState,
                    onTogglePlay = onToggleAudioPlay,
                    title = attachment.title,
                    onSeek = onSeekAudio,
                    onCycleSpeed = onCycleAudioSpeed
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (attachment.isAvailableOffline) {
                        MaterialTagBadge(
                            text = stringResource(Res.string.offline_ready_badge),
                            color = Theme.colorScheme.primary
                        )
                    } else {
                        Box(modifier = Modifier.size(1.dp))
                    }
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.save_to_device),
                        state = if (isBusy) AppButtonState.Loading else AppButtonState.Enabled,
                        onClick = onSave
                    )
                }
            }
        }

        MaterialAttachmentType.LINK -> {
            val provider = attachment.linkProvider ?: MaterialLinkProvider.GENERIC
            val brandColor = provider.toBrandColor(Theme.colorScheme)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Theme.colorScheme.surface)
                    .border(1.dp, brandColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = attachment.title,
                        style = Theme.typography.titleSmall,
                        color = Theme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    MaterialTagBadge(
                        text = stringResource(provider.toLabelResource()),
                        color = brandColor
                    )
                }
                attachment.externalUrl?.let { url ->
                    Text(
                        text = url,
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        type = AppButtonType.Primary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.open_link),
                        onClick = onOpenLink,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.copy_link),
                        onClick = onCopyLink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Theme.colorScheme.surface)
                    .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpen)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (attachment.attachmentType == MaterialAttachmentType.IMAGE) {
                    val imageModel = attachment.localOfflinePath ?: attachment.fileUrl
                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = attachment.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = attachment.title,
                            style = Theme.typography.titleSmall,
                            color = Theme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MaterialTagBadge(
                                text = stringResource(attachment.attachmentType.toLabelResource()),
                                color = attachment.attachmentType.toBadgeColor(Theme.colorScheme)
                            )
                            val sizeLabel = formatFileSize(attachment.fileSizeBytes)
                            if (sizeLabel.isNotBlank()) {
                                MaterialTagBadge(
                                    text = sizeLabel,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (attachment.isAvailableOffline) {
                                MaterialTagBadge(
                                    text = stringResource(Res.string.offline_ready_badge),
                                    color = Theme.colorScheme.primary
                                )
                            }
                        }
                    }
                    AppButton(
                        type = AppButtonType.Secondary,
                        size = AppButtonSize.Small,
                        text = stringResource(Res.string.save_to_device),
                        state = if (isBusy) AppButtonState.Loading else AppButtonState.Enabled,
                        onClick = onSave
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MaterialDetailsContentPreview() {
    Theme {
        MaterialDetailsContent(
            state = MaterialDetailsUiState(
                materialId = 1L,
                initialTitle = "Agpeya Study",
                isLoading = false,
                details = StudentMaterialDetails(
                    id = 1L,
                    title = "Agpeya Study",
                    description = "Read carefully before next week's exam.",
                    levelId = 1L,
                    levelName = "Level 1",
                    topicId = 1L,
                    topicName = "Hymns",
                    lessonId = null,
                    lessonName = null,
                    linkedExamId = 10L,
                    linkedExamTitle = "Midterm Hymns Exam",
                    targetYears = emptyList(),
                    pinnedByAdmin = true,
                    publishedAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                    studied = false,
                    studiedAt = null,
                    bookmarked = true,
                    bookmarkedAt = null,
                    openCount = 3,
                    attachments = listOf(
                        MaterialAttachment(
                            id = 1L,
                            materialId = 1L,
                            attachmentType = MaterialAttachmentType.PDF,
                            title = "Agpeya Guide.pdf",
                            displayOrder = 0,
                            fileUrl = null,
                            externalUrl = null,
                            linkProvider = null,
                            originalFileName = "Agpeya Guide.pdf",
                            mimeType = "application/pdf",
                            fileSizeBytes = 250_000L,
                            durationSeconds = null,
                            createdAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                            localOfflinePath = "/local/agpeya.pdf"
                        ),
                        MaterialAttachment(
                            id = 2L,
                            materialId = 1L,
                            attachmentType = MaterialAttachmentType.LINK,
                            title = "YouTube Lesson",
                            displayOrder = 1,
                            fileUrl = null,
                            externalUrl = "https://youtube.com/watch?v=123",
                            linkProvider = MaterialLinkProvider.YOUTUBE,
                            originalFileName = null,
                            mimeType = null,
                            fileSizeBytes = 0L,
                            durationSeconds = null,
                            createdAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                            localOfflinePath = null
                        )
                    ),
                    linkedExam = null
                )
            ),
            audioState = AudioControllerState(),
            listener = object : MaterialDetailsInteractionListener {
                override fun onClickBack() = Unit
                override fun onRetry() = Unit
                override fun onToggleStudied() = Unit
                override fun onToggleBookmark() = Unit
                override fun onRequestStartLinkedExam() = Unit
                override fun onConfirmStartLinkedExam() = Unit
                override fun onDismissStartExamDialog() = Unit
                override fun onClickViewLinkedExamResult() = Unit
                override fun onOpenAttachment(attachment: MaterialAttachment) = Unit
                override fun onSaveAttachment(attachment: MaterialAttachment) = Unit
                override fun onClickExternalLink(attachment: MaterialAttachment) = Unit
                override fun onCopyLink(attachment: MaterialAttachment) = Unit
                override fun onDismissPdfViewer() = Unit
                override fun onRetryPdfViewer() = Unit
                override fun onDismissImageViewer() = Unit
                override fun onDismissVideoViewer() = Unit
                override fun onRetryVideoViewer() = Unit
            },
            onToggleAudioPlay = {},
            onOpenExternalLink = {},
            onCopyExternalLink = {},
            onSeekAudio = {},
            onCycleAudioSpeed = {}
        )
    }
}

@Composable
private fun LinkedExamBottomCard(
    linkedExam: LinkedExamInfo,
    onStartOrContinue: () -> Unit,
    onViewResult: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Theme.colorScheme.primary.copy(alpha = 0.08f))
            .border(1.dp, Theme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(Res.string.linked_exam_label),
                    style = Theme.typography.labelMedium,
                    color = Theme.colorScheme.primary
                )
                Text(
                    text = linkedExam.title,
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        when {
            linkedExam.status == StudentExamStatus.ACTIVE -> {
                AppButton(
                    type = AppButtonType.Primary,
                    size = AppButtonSize.Small,
                    text = stringResource(
                        if (linkedExam.hasInProgressAttempt) Res.string.continue_exam else Res.string.start_linked_exam
                    ),
                    onClick = onStartOrContinue,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            linkedExam.status == StudentExamStatus.SUBMITTED -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MaterialTagBadge(
                        text = stringResource(Res.string.exam_already_completed),
                        color = Theme.colorScheme.secondary
                    )
                    if (linkedExam.canViewDetailedReview) {
                        AppButton(
                            type = AppButtonType.Secondary,
                            size = AppButtonSize.Small,
                            text = stringResource(Res.string.view_exam_result),
                            onClick = onViewResult
                        )
                    }
                }
            }

            linkedExam.status == StudentExamStatus.UPCOMING -> {
                MaterialTagBadge(
                    text = stringResource(Res.string.exam_upcoming_status),
                    color = Theme.colorScheme.tertiary
                )
            }

            linkedExam.status == StudentExamStatus.BLOCKED -> {
                MaterialTagBadge(
                    text = stringResource(Res.string.exam_blocked_status),
                    color = Theme.colorScheme.error
                )
            }

            linkedExam.status == StudentExamStatus.MISSED -> {
                MaterialTagBadge(
                    text = if (linkedExam.examType == ExamType.DIRECT_GRADE) {
                        stringResource(Res.string.exam_direct_grade_status)
                    } else {
                        stringResource(Res.string.exam_missed_status)
                    },
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StartLinkedExamDialogContent(
    isStudied: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.start_exam_confirm_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )
        Text(
            text = stringResource(Res.string.start_exam_confirm_message),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant
        )
        if (!isStudied) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.tertiary.copy(alpha = 0.12f))
                    .padding(10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.start_exam_not_studied_warning),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.back_to_study),
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.start_exam_action),
                onClick = onConfirm,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
