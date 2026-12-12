package com.teEcclesia.exams.presentation.screen.studentExamResult

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.dialog.ImageViewerDialog
import com.teEcclesia.designsystem.components.dialog.PdfViewerDialog
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.domain.model.StudentExamResultDetail
import com.teEcclesia.exams.domain.model.StudentResultOptionReview
import com.teEcclesia.exams.domain.model.StudentResultQuestionReview
import com.teEcclesia.exams.domain.model.StudentResultStatus
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import com.teEcclesia.exams.presentation.audio.ExamAudioState
import com.teEcclesia.exams.presentation.audio.rememberExamAudioController
import com.teEcclesia.exams.presentation.screen.studentExamResult.components.StudentResultHeroCard
import com.teEcclesia.exams.presentation.screen.studentExamResult.components.StudentResultQuestionCard
import com.teEcclesia.exams.presentation.shared.components.ExamsEmptyState
import com.teEcclesia.exams.presentation.shared.components.ExamsErrorState
import com.teEcclesia.exams.presentation.shared.components.TakeExamShimmer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_result_title
import teecclesia.designsystem.generated.resources.failed_to_load_exam_result
import teecclesia.designsystem.generated.resources.no_result_questions_available

@Composable
fun StudentExamResultScreen(
    examId: Long,
    examTitle: String,
    viewModel: StudentExamResultViewModel = koinViewModel(
        parameters = { parametersOf(examId, examTitle) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val audioController = rememberExamAudioController()
    val audioState by audioController.state.collectAsStateWithLifecycle()

    StudentExamResultContent(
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
private fun StudentExamResultContent(
    state: StudentExamResultUiState,
    audioState: ExamAudioState,
    onToggleAudioUrl: (String, String) -> Unit,
    listener: StudentExamResultInteractionListener
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = state.detail?.examTitle ?: state.examTitle,
            subtitle = stringResource(Res.string.exam_result_title),
            onClickBack = listener::onClickBack
        )

        when {
            state.isLoading -> {
                TakeExamShimmer(modifier = Modifier.weight(1f))
            }
            state.isError && state.detail == null -> {
                ExamsErrorState(
                    message = stringResource(Res.string.failed_to_load_exam_result),
                    onRetry = listener::onRetry
                )
            }
            state.detail != null -> {
                val detail = state.detail
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "hero_card") {
                        StudentResultHeroCard(detail = detail)
                    }

                    if (detail.questions.isEmpty()) {
                        item(key = "empty_questions") {
                            ExamsEmptyState(
                                message = stringResource(Res.string.no_result_questions_available),
                                scrollable = false
                            )
                        }
                    } else {
                        items(
                            items = detail.questions,
                            key = { it.questionId }
                        ) { question ->
                            StudentResultQuestionCard(
                                question = question,
                                showCorrectAnswers = detail.showCorrectAnswers,
                                audioState = audioState,
                                onClickZoomImage = listener::onClickZoomImage,
                                onClickOpenFile = listener::onClickOpenFile,
                                onToggleAudioUrl = onToggleAudioUrl
                            )
                        }
                    }
                }
            }
        }
    }

    ImageViewerDialog(
        isVisible = state.zoomImageUrl != null,
        model = state.zoomImageUrl,
        onDismiss = listener::onDismissImageViewer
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
private fun StudentExamResultScreenPreview() {
    Theme {
        StudentExamResultContent(
            state = StudentExamResultUiState(
                examTitle = "Coptic Hymns Midterm",
                isLoading = false,
                detail = StudentExamResultDetail(
                    examId = 1L,
                    examTitle = "Coptic Hymns Midterm",
                    examType = ExamType.ONLINE,
                    attemptId = "attempt-1",
                    resultStatus = StudentResultStatus.PUBLISHED,
                    resultVisibilityMode = ResultVisibilityMode.QUESTIONS_AND_FEEDBACK,
                    showCorrectAnswers = true,
                    gradingStatus = SubmissionGradingStatus.FULLY_GRADED,
                    earnedScore = 18.0,
                    maxPossibleScore = 20.0,
                    percentage = 90.0,
                    passingScore = 10.0,
                    passed = true,
                    graderNotes = "Well done!",
                    submittedAt = LocalDateTime(LocalDate(2026, 6, 1), LocalTime(10, 45)),
                    gradedAt = LocalDateTime(LocalDate(2026, 6, 2), LocalTime(15, 20)),
                    resultsPublishedAt = LocalDateTime(LocalDate(2026, 6, 3), LocalTime(9, 0)),
                    questions = listOf(
                        StudentResultQuestionReview(
                            questionId = 1L,
                            questionOrder = 1,
                            questionType = QuestionType.TRUE_FALSE,
                            difficulty = QuestionDifficulty.EASY,
                            questionText = "The Trisagion hymn is chanted before the Gospel.",
                            questionImageUrl = null,
                            maxPoints = 2.0,
                            gradingStatus = AnswerGradingStatus.AUTO_GRADED,
                            isCorrect = true,
                            earnedPoints = 2.0,
                            graderFeedback = null,
                            studentAnswerText = null,
                            studentSelectedBoolean = true,
                            correctBoolean = true,
                            acceptedAnswers = emptyList(),
                            options = emptyList(),
                            blankReviews = emptyList(),
                            fileUrl = null,
                            fileName = null,
                            fileMimeType = null,
                            fileSizeBytes = null,
                            audioDurationSeconds = null
                        ),
                        StudentResultQuestionReview(
                            questionId = 2L,
                            questionOrder = 2,
                            questionType = QuestionType.MULTIPLE_CHOICE_SINGLE,
                            difficulty = QuestionDifficulty.MEDIUM,
                            questionText = "Select the correct season for Kiahk hymns:",
                            questionImageUrl = null,
                            maxPoints = 2.0,
                            gradingStatus = AnswerGradingStatus.AUTO_GRADED,
                            isCorrect = false,
                            earnedPoints = 0.0,
                            graderFeedback = "Review the annual calendar section.",
                            studentAnswerText = null,
                            studentSelectedBoolean = null,
                            correctBoolean = null,
                            acceptedAnswers = emptyList(),
                            options = listOf(
                                StudentResultOptionReview(
                                    id = 1L,
                                    optionText = "Fast of Nativity",
                                    matchText = null,
                                    correctOrder = null,
                                    isCorrectOption = true,
                                    wasSelectedByStudent = false,
                                    studentMatchedText = null,
                                    studentOrder = null,
                                    isItemCorrect = null
                                ),
                                StudentResultOptionReview(
                                    id = 2L,
                                    optionText = "Great Lent",
                                    matchText = null,
                                    correctOrder = null,
                                    isCorrectOption = false,
                                    wasSelectedByStudent = true,
                                    studentMatchedText = null,
                                    studentOrder = null,
                                    isItemCorrect = false
                                )
                            ),
                            blankReviews = emptyList(),
                            fileUrl = null,
                            fileName = null,
                            fileMimeType = null,
                            fileSizeBytes = null,
                            audioDurationSeconds = null
                        )
                    )
                )
            ),
            audioState = ExamAudioState(),
            onToggleAudioUrl = { _, _ -> },
            listener = object : StudentExamResultInteractionListener {
                override fun onClickBack() = Unit
                override fun onRetry() = Unit
                override fun onClickZoomImage(imageUrl: String) = Unit
                override fun onDismissImageViewer() = Unit
                override fun onClickOpenFile(url: String, mimeType: String?) = Unit
                override fun onDismissPdfViewer() = Unit
                override fun onRetryLoadPdf() = Unit
                override fun onAudioPlaybackError(throwable: Throwable) = Unit
            }
        )
    }
}
