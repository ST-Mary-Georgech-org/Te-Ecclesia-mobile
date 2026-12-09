package com.teEcclesia.exams.presentation.screen.studentExamResult.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.domain.model.StudentExamResultDetail
import com.teEcclesia.exams.domain.model.StudentResultStatus
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_type_direct_grade
import teecclesia.designsystem.generated.resources.graded_at_label
import teecclesia.designsystem.generated.resources.grader_notes_label
import teecclesia.designsystem.generated.resources.passing_score_value
import teecclesia.designsystem.generated.resources.result_pending_grading
import teecclesia.designsystem.generated.resources.result_score_with_percentage
import teecclesia.designsystem.generated.resources.result_status_absent
import teecclesia.designsystem.generated.resources.result_status_failed
import teecclesia.designsystem.generated.resources.result_status_passed
import teecclesia.designsystem.generated.resources.score_out_of
import teecclesia.designsystem.generated.resources.submitted_at_label

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentResultHeroCard(
    detail: StudentExamResultDetail,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (detail.examType == ExamType.DIRECT_GRADE) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_type_direct_grade),
                    color = Theme.colorScheme.tertiary
                )
            }

            when (detail.resultStatus) {
                StudentResultStatus.PUBLISHED -> {
                    val passed = detail.passed
                    if (passed != null) {
                        ExamTagBadge(
                            text = stringResource(
                                if (passed) Res.string.result_status_passed else Res.string.result_status_failed
                            ),
                            color = if (passed) Theme.colorScheme.primary else Theme.colorScheme.error
                        )
                    }
                }
                StudentResultStatus.PENDING_GRADING -> {
                    ExamTagBadge(
                        text = stringResource(Res.string.result_pending_grading),
                        color = Theme.colorScheme.tertiary
                    )
                }
                StudentResultStatus.ABSENT -> {
                    ExamTagBadge(
                        text = stringResource(Res.string.result_status_absent),
                        color = Theme.colorScheme.error
                    )
                }
                StudentResultStatus.HIDDEN -> Unit
            }
        }

        val earned = detail.earnedScore
        val maxScore = detail.maxPossibleScore
        if (detail.resultStatus == StudentResultStatus.PUBLISHED && earned != null && maxScore != null) {
            val percentage = detail.percentage
            val scoreText = if (percentage != null) {
                stringResource(
                    Res.string.result_score_with_percentage,
                    earned.formatScore(),
                    maxScore.formatScore(),
                    percentage.formatScore()
                )
            } else {
                stringResource(
                    Res.string.score_out_of,
                    earned.formatScore(),
                    maxScore.formatScore()
                )
            }
            Text(
                text = scoreText,
                style = Theme.typography.headlineSmall,
                color = if (detail.passed == false) Theme.colorScheme.error else Theme.colorScheme.primary
            )
        }

        val passingScore = detail.passingScore
        if (passingScore != null) {
            Text(
                text = stringResource(Res.string.passing_score_value, passingScore.formatScore()),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        val submittedAt = detail.submittedAt
        if (submittedAt != null) {
            Text(
                text = stringResource(Res.string.submitted_at_label, submittedAt.format()),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        val gradedAt = detail.gradedAt
        if (gradedAt != null) {
            Text(
                text = stringResource(Res.string.graded_at_label, gradedAt.format()),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        val notes = detail.graderNotes
        if (!notes.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(Res.string.grader_notes_label),
                    style = Theme.typography.labelLarge,
                    color = Theme.colorScheme.primary
                )
                Text(
                    text = notes,
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground
                )
            }
        }
    }
}

@Preview
@Composable
private fun StudentResultHeroCardPreview() {
    Theme {
        StudentResultHeroCard(
            detail = StudentExamResultDetail(
                examId = 1L,
                examTitle = "Coptic Hymns Midterm",
                examType = ExamType.ONLINE,
                attemptId = "attempt-1",
                resultStatus = StudentResultStatus.PUBLISHED,
                resultVisibilityMode = ResultVisibilityMode.QUESTIONS_AND_FEEDBACK,
                showCorrectAnswers = true,
                gradingStatus = SubmissionGradingStatus.FULLY_GRADED,
                earnedScore = 17.5,
                maxPossibleScore = 20.0,
                percentage = 87.5,
                passingScore = 10.0,
                passed = true,
                graderNotes = "Great effort overall. Review question 3 for minor pronunciation notes.",
                submittedAt = LocalDateTime(LocalDate(2026, 6, 1), LocalTime(10, 45)),
                gradedAt = LocalDateTime(LocalDate(2026, 6, 2), LocalTime(15, 20)),
                resultsPublishedAt = LocalDateTime(LocalDate(2026, 6, 3), LocalTime(9, 0)),
                questions = emptyList()
            )
        )
    }
}
