package com.teEcclesia.exams.presentation.screen.adminGradeSubmission

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.audio.rememberExamAudioController
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components.EditAttemptMaxScoreDialog
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components.GradeAnswerCard
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components.GradingHistoryBottomSheet
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components.SubmissionActionPill
import com.teEcclesia.exams.presentation.shared.components.ExamConfirmDialog
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.components.TakeExamShimmer
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.toBadgeColor
import com.teEcclesia.exams.presentation.shared.mapper.toBannerMessageResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.archive_submission
import teecclesia.designsystem.generated.resources.confirm_archive_submission_message
import teecclesia.designsystem.generated.resources.confirm_archive_submission_title
import teecclesia.designsystem.generated.resources.confirm_unarchive_submission_message
import teecclesia.designsystem.generated.resources.confirm_unarchive_submission_title
import teecclesia.designsystem.generated.resources.current_total_score
import teecclesia.designsystem.generated.resources.edit_max_score
import teecclesia.designsystem.generated.resources.exam_resource_copied_label
import teecclesia.designsystem.generated.resources.exam_resource_no
import teecclesia.designsystem.generated.resources.exam_resource_opened_label
import teecclesia.designsystem.generated.resources.exam_resource_tracking_title
import teecclesia.designsystem.generated.resources.exam_resource_yes_at
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.filter_needs_review_only
import teecclesia.designsystem.generated.resources.grade_submission_title
import teecclesia.designsystem.generated.resources.grading_history_title
import teecclesia.designsystem.generated.resources.grading_progress
import teecclesia.designsystem.generated.resources.save_grading
import teecclesia.designsystem.generated.resources.submission_archived_banner
import teecclesia.designsystem.generated.resources.unarchive_submission

@Composable
fun AdminGradeSubmissionScreen(
    examId: Long,
    attemptId: String,
    studentName: String,
    viewModel: AdminGradeSubmissionViewModel = koinViewModel(
        parameters = { parametersOf(examId, attemptId, studentName) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val audioController = rememberExamAudioController()
    val audioState by audioController.state.collectAsStateWithLifecycle()

    AdminGradeSubmissionContent(
        state = state,
        audioState = audioState,
        onToggleAudioUrl = { key, url ->
            audioController.togglePlayUrl(
                key = key,
                url = url,
                onError = viewModel::onAudioPlaybackError
            )
        },
        listener = viewModel
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminGradeSubmissionContent(
    state: AdminGradeSubmissionUiState,
    audioState: ExamAudioState,
    onToggleAudioUrl: (String, String) -> Unit,
    listener: AdminGradeSubmissionInteractionListener
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = state.detail?.studentName ?: state.studentName,
            subtitle = stringResource(Res.string.grade_submission_title),
            onClickBack = listener::onClickBack
        )

        when {
            state.isLoading -> {
                TakeExamShimmer(modifier = Modifier.weight(1f))
            }

            state.isError || state.detail == null -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_submissions),
                    onRetry = listener::onReload,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                val detail = state.detail
                val visibleAnswers = state.visibleAnswers()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (detail.isArchived) {
                        val archivedMeta = listOfNotNull(
                            detail.archivedByName?.takeIf { it.isNotBlank() },
                            detail.archivedAt?.format()?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ")

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Theme.colorScheme.error.copy(alpha = 0.12f))
                                .border(1.dp, Theme.colorScheme.error, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.submission_archived_banner),
                                style = Theme.typography.labelLarge,
                                color = Theme.colorScheme.error
                            )
                            if (archivedMeta.isNotBlank()) {
                                Text(
                                    text = archivedMeta,
                                    style = Theme.typography.bodySmall,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    val reasonBanner = detail.submissionReason.toBannerMessageResource()
                    if (reasonBanner != null) {
                        val reasonColor = detail.submissionReason.toBadgeColor(Theme.colorScheme)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(reasonColor.copy(alpha = 0.12f))
                                .border(1.dp, reasonColor, RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = stringResource(reasonBanner),
                                style = Theme.typography.labelLarge,
                                color = reasonColor
                            )
                        }
                    }

                    if (detail.examResourceUrl != null || detail.resourceLinkOpenedAt != null || detail.resourceLinkCopiedAt != null) {
                        val isNeitherOpenedNorCopied =
                            detail.resourceLinkOpenedAt == null && detail.resourceLinkCopiedAt == null
                        val cardBackground = if (isNeitherOpenedNorCopied) {
                            Theme.colorScheme.errorContainer
                        } else {
                            Theme.colorScheme.surfaceVariant
                        }
                        val titleColor = if (isNeitherOpenedNorCopied) {
                            Theme.colorScheme.error
                        } else {
                            Theme.colorScheme.onSurface
                        }
                        val openedText = detail.resourceLinkOpenedAt?.let { openedAt ->
                            stringResource(Res.string.exam_resource_yes_at, openedAt.format())
                        } ?: stringResource(Res.string.exam_resource_no)
                        val copiedText = detail.resourceLinkCopiedAt?.let { copiedAt ->
                            stringResource(Res.string.exam_resource_yes_at, copiedAt.format())
                        } ?: stringResource(Res.string.exam_resource_no)
                        val cardModifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(cardBackground)
                            .let { base ->
                                if (isNeitherOpenedNorCopied) {
                                    base.border(1.dp, Theme.colorScheme.error, RoundedCornerShape(10.dp))
                                } else {
                                    base
                                }
                            }
                            .padding(12.dp)
                        Column(
                            modifier = cardModifier,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.exam_resource_tracking_title),
                                style = Theme.typography.labelLarge,
                                color = titleColor
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${stringResource(Res.string.exam_resource_opened_label)}:",
                                    style = Theme.typography.bodySmall,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = openedText,
                                    style = Theme.typography.bodySmall,
                                    color = if (detail.resourceLinkOpenedAt == null) {
                                        Theme.colorScheme.error
                                    } else {
                                        Theme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${stringResource(Res.string.exam_resource_copied_label)}:",
                                    style = Theme.typography.bodySmall,
                                    color = Theme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = copiedText,
                                    style = Theme.typography.bodySmall,
                                    color = if (detail.resourceLinkCopiedAt == null) {
                                        Theme.colorScheme.error
                                    } else {
                                        Theme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Theme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    Res.string.current_total_score,
                                    state.liveComputedTotalScore().formatScore(),
                                    detail.maxPossibleScore.formatScore()
                                ),
                                style = Theme.typography.titleSmall,
                                color = Theme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            if (!detail.isArchived) {
                                SubmissionActionPill(
                                    text = stringResource(Res.string.edit_max_score),
                                    accentColor = Theme.colorScheme.primary,
                                    isLoading = false,
                                    onClick = listener::onClickEditMaxScore
                                )
                            }
                        }

                        Text(
                            text = stringResource(
                                Res.string.grading_progress,
                                state.reviewedManualCount(),
                                state.totalManualCount()
                            ),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SubmissionActionPill(
                                text = stringResource(Res.string.grading_history_title),
                                accentColor = Theme.colorScheme.secondary,
                                isLoading = false,
                                onClick = listener::onClickGradingHistory
                            )
                            SubmissionActionPill(
                                text = stringResource(
                                    if (detail.isArchived) {
                                        Res.string.unarchive_submission
                                    } else {
                                        Res.string.archive_submission
                                    }
                                ),
                                accentColor = if (detail.isArchived) {
                                    Theme.colorScheme.primary
                                } else {
                                    Theme.colorScheme.error
                                },
                                isLoading = state.isArchiving,
                                onClick = listener::onClickArchiveToggle
                            )
                        }

                        LabeledToggleRow(
                            label = stringResource(Res.string.filter_needs_review_only),
                            checked = state.filterNeedsReviewOnly,
                            onCheckedChange = listener::onToggleFilterNeedsReview
                        )
                    }

                    visibleAnswers.forEach { answer ->
                        val draft = state.gradeDrafts[answer.answerId] ?: AnswerGradeDraft(
                            earnedPointsText = "",
                            feedback = "",
                            isEditingOverride = !detail.isArchived && !answer.isAutoGraded
                        )
                        GradeAnswerCard(
                            answer = answer,
                            draft = draft,
                            isOutOfRange = state.isScoreOutOfRange(answer),
                            isArchived = detail.isArchived,
                            audioState = audioState,
                            onEnableOverride = { listener.onEnableOverride(answer.answerId) },
                            onEarnedPointsChange = {
                                listener.onEarnedPointsChange(answer.answerId, it)
                            },
                            onQuickScore = { points ->
                                listener.onQuickScore(answer.answerId, points)
                            },
                            onFeedbackChange = { listener.onFeedbackChange(answer.answerId, it) },
                            onClickZoomImage = listener::onClickZoomImage,
                            onClickOpenFile = listener::onClickOpenFile,
                            onToggleAudioUrl = onToggleAudioUrl
                        )
                    }

                    if (!detail.isArchived) {
                        AppButton(
                            type = AppButtonType.Primary,
                            text = stringResource(Res.string.save_grading),
                            onClick = listener::onClickSaveGrading,
                            state = when {
                                state.isSaving -> AppButtonState.Loading
                                !state.isSaveEnabled() -> AppButtonState.Disabled
                                else -> AppButtonState.Enabled
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }

    val currentDetail = state.detail
    if (currentDetail != null) {
        ExamConfirmDialog(
            isVisible = state.showArchiveConfirmDialog,
            title = stringResource(
                if (currentDetail.isArchived) {
                    Res.string.confirm_unarchive_submission_title
                } else {
                    Res.string.confirm_archive_submission_title
                }
            ),
            message = stringResource(
                if (currentDetail.isArchived) {
                    Res.string.confirm_unarchive_submission_message
                } else {
                    Res.string.confirm_archive_submission_message
                }
            ),
            confirmText = stringResource(
                if (currentDetail.isArchived) {
                    Res.string.unarchive_submission
                } else {
                    Res.string.archive_submission
                }
            ),
            onConfirm = listener::onConfirmArchiveToggle,
            onDismiss = listener::onDismissArchiveConfirmDialog,
            isDestructive = !currentDetail.isArchived
        )
    }

    EditAttemptMaxScoreDialog(
        isVisible = state.showEditMaxScoreDialog,
        maxScoreText = state.editMaxScoreText,
        isError = state.isEditMaxScoreInvalid(),
        isSaving = state.isUpdatingMaxScore,
        isConfirmEnabled = state.isEditMaxScoreConfirmEnabled(),
        onMaxScoreChange = listener::onEditMaxScoreTextChange,
        onConfirm = listener::onConfirmEditMaxScore,
        onDismiss = listener::onDismissEditMaxScoreDialog
    )

    GradingHistoryBottomSheet(
        isVisible = state.isGradingHistoryVisible,
        logs = state.gradingHistory,
        isLoading = state.isLoadingHistory,
        isLoadingMore = state.isLoadingMoreHistory,
        isError = state.isHistoryError,
        onRetry = listener::onRetryGradingHistory,
        onLoadMore = listener::onLoadMoreGradingHistory,
        onDismiss = listener::onDismissGradingHistory
    )

    ImageViewerDialog(
        isVisible = state.zoomImageUrl != null,
        model = state.zoomImageUrl,
        onDismiss = listener::onDismissZoomImage
    )

    PdfViewerDialog(
        isVisible = state.isPdfViewerVisible,
        pdf = state.pdfBytes,
        onDismiss = listener::onDismissPdfViewer,
        isLoading = state.isLoadingPdf,
        isError = state.isPdfError,
        onRetry = listener::onRetryLoadPdf
    )
}

@Preview
@Composable
private fun AdminGradeSubmissionScreenPreview() {
    Theme {
        AdminGradeSubmissionContent(
            state = AdminGradeSubmissionUiState(
                examId = 1L,
                attemptId = "uuid-1",
                studentName = "مارك جورج",
                isLoading = false,
                isError = false
            ),
            audioState = ExamAudioState(),
            onToggleAudioUrl = { _, _ -> },
            listener = object : AdminGradeSubmissionInteractionListener {
                override fun onClickBack() = Unit
                override fun onReload() = Unit
                override fun onToggleFilterNeedsReview(enabled: Boolean) = Unit
                override fun onEnableOverride(answerId: Long) = Unit
                override fun onEarnedPointsChange(answerId: Long, text: String) = Unit
                override fun onQuickScore(answerId: Long, points: Double) = Unit
                override fun onFeedbackChange(answerId: Long, text: String) = Unit
                override fun onClickZoomImage(url: String) = Unit
                override fun onDismissZoomImage() = Unit
                override fun onClickOpenFile(url: String, mimeType: String?) = Unit
                override fun onDismissPdfViewer() = Unit
                override fun onRetryLoadPdf() = Unit
                override fun onAudioPlaybackError(throwable: Throwable) = Unit
                override fun onClickSaveGrading() = Unit
                override fun onClickArchiveToggle() = Unit
                override fun onDismissArchiveConfirmDialog() = Unit
                override fun onConfirmArchiveToggle() = Unit
                override fun onClickEditMaxScore() = Unit
                override fun onEditMaxScoreTextChange(text: String) = Unit
                override fun onDismissEditMaxScoreDialog() = Unit
                override fun onConfirmEditMaxScore() = Unit
                override fun onClickGradingHistory() = Unit
                override fun onDismissGradingHistory() = Unit
                override fun onRetryGradingHistory() = Unit
                override fun onLoadMoreGradingHistory() = Unit
            }
        )
    }
}
