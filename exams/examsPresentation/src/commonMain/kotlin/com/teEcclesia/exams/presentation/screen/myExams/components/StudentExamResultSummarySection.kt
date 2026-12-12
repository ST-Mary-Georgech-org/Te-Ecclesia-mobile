package com.teEcclesia.exams.presentation.screen.myExams.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.exams.domain.model.StudentResultStatus
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.grader_notes_label
import teecclesia.designsystem.generated.resources.result_pending_grading
import teecclesia.designsystem.generated.resources.result_score_with_percentage
import teecclesia.designsystem.generated.resources.result_status_absent
import teecclesia.designsystem.generated.resources.result_status_failed
import teecclesia.designsystem.generated.resources.result_status_passed
import teecclesia.designsystem.generated.resources.score_out_of
import teecclesia.designsystem.generated.resources.view_result_details

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentExamResultSummarySection(
    exam: StudentExamSummary,
    onClickViewResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (exam.resultStatus) {
            StudentResultStatus.PUBLISHED -> {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val earned = exam.earnedScore
                    val maxScore = exam.maxPossibleScore ?: exam.totalScore
                    if (earned != null) {
                        val scoreText = if (maxScore > 0.0) {
                            val percentage = ((earned / maxScore) * 100.0).formatScore()
                            stringResource(
                                Res.string.result_score_with_percentage,
                                earned.formatScore(),
                                maxScore.formatScore(),
                                percentage
                            )
                        } else {
                            stringResource(
                                Res.string.score_out_of,
                                earned.formatScore(),
                                maxScore.formatScore()
                            )
                        }
                        ExamTagBadge(
                            text = scoreText,
                            color = Theme.colorScheme.primary
                        )
                    }

                    val passed = exam.passed
                    if (passed != null) {
                        ExamTagBadge(
                            text = stringResource(
                                if (passed) Res.string.result_status_passed else Res.string.result_status_failed
                            ),
                            color = if (passed) Theme.colorScheme.primary else Theme.colorScheme.error
                        )
                    }
                }

                val notes = exam.graderNotes
                if (!notes.isNullOrBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Theme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.grader_notes_label),
                            style = Theme.typography.labelSmall,
                            color = Theme.colorScheme.primary
                        )
                        Text(
                            text = notes,
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (exam.canViewDetailedReview) {
                    AppButton(
                        type = AppButtonType.Secondary,
                        text = stringResource(Res.string.view_result_details),
                        onClick = onClickViewResult,
                        modifier = Modifier.fillMaxWidth()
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

            StudentResultStatus.HIDDEN, null -> Unit
        }
    }
}

@Preview
@Composable
private fun StudentExamResultSummarySectionPreview() {
    Theme {
        StudentExamResultSummarySection(
            exam = StudentExamSummary(
                id = 1L,
                title = "Hymns Exam",
                description = null,
                totalScore = 20.0,
                startAt = LocalDateTime(LocalDate(2026, 6, 1), LocalTime(10, 0)),
                endAt = LocalDateTime(LocalDate(2026, 6, 1), LocalTime(12, 0)),
                status = StudentExamStatus.SUBMITTED,
                questionCount = 10,
                blockInfo = null,
                examType = ExamType.ONLINE,
                resultsPublished = true,
                resultStatus = StudentResultStatus.PUBLISHED,
                earnedScore = 18.0,
                maxPossibleScore = 20.0,
                passingScore = 10.0,
                passed = true,
                graderNotes = "Well done! Great performance on Coptic responses.",
                canViewDetailedReview = true,
                durationMinutes = null,
                attemptEffectiveEndAt = null
            ),
            onClickViewResult = {}
        )
    }
}
