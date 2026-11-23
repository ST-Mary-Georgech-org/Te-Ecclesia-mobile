package com.teEcclesia.exams.presentation.screen.adminGradeSubmission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.audio.rememberExamAudioController
import com.teEcclesia.exams.presentation.screen.adminGradeSubmission.components.GradeAnswerCard
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.exams.presentation.shared.components.TakeExamShimmer
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.current_total_score
import teecclesia.designsystem.generated.resources.failed_to_load_submissions
import teecclesia.designsystem.generated.resources.filter_needs_review_only
import teecclesia.designsystem.generated.resources.grade_submission_title
import teecclesia.designsystem.generated.resources.grading_progress
import teecclesia.designsystem.generated.resources.save_grading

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
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Theme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.current_total_score,
                                state.liveComputedTotalScore().formatScore(),
                                detail.maxPossibleScore.formatScore()
                            ),
                            style = Theme.typography.titleSmall,
                            color = Theme.colorScheme.primary
                        )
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
                    LabeledToggleRow(
                        label = stringResource(Res.string.filter_needs_review_only),
                        checked = state.filterNeedsReviewOnly,
                        onCheckedChange = listener::onToggleFilterNeedsReview
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    visibleAnswers.forEach { answer ->
                        val draft = state.gradeDrafts[answer.answerId] ?: AnswerGradeDraft(
                            earnedPointsText = "",
                            feedback = "",
                            isEditingOverride = !answer.isAutoGraded
                        )
                        GradeAnswerCard(
                            answer = answer,
                            draft = draft,
                            isOutOfRange = state.isScoreOutOfRange(answer),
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
            }
        )
    }
}
