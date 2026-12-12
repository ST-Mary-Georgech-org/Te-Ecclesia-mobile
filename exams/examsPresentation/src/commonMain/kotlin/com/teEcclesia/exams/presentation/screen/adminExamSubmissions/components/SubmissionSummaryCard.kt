package com.teEcclesia.exams.presentation.screen.adminExamSubmissions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.model.AppFlavor
import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import com.teEcclesia.exams.presentation.shared.mapper.toBadgeColor
import com.teEcclesia.exams.presentation.shared.mapper.toBadgeLabelResource
import com.teEcclesia.exams.presentation.shared.mapper.toLabelResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.auto_score_prefix
import teecclesia.designsystem.generated.resources.badge_kids_version
import teecclesia.designsystem.generated.resources.exam_resource_copied_badge
import teecclesia.designsystem.generated.resources.exam_resource_not_opened_badge
import teecclesia.designsystem.generated.resources.exam_resource_opened_badge
import teecclesia.designsystem.generated.resources.pending_questions_count
import teecclesia.designsystem.generated.resources.score_out_of

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmissionSummaryCard(
    submission: AdminSubmissionSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickableNoRipple(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = submission.studentName,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            ExamTagBadge(
                text = stringResource(submission.gradingStatus.toLabelResource()),
                color = submission.gradingStatus.toBadgeColor(Theme.colorScheme)
            )
        }

        Text(
            text = submission.submittedAt.format(),
            style = Theme.typography.bodySmall,
            color = Theme.colorScheme.onSurfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val totalScore = submission.totalScore
            val scoreText = if (totalScore != null) {
                stringResource(
                    Res.string.score_out_of,
                    totalScore.formatScore(),
                    submission.maxPossibleScore.formatScore()
                )
            } else {
                stringResource(
                    Res.string.auto_score_prefix,
                    submission.autoGradedScore.formatScore(),
                    submission.maxPossibleScore.formatScore()
                )
            }
            ExamTagBadge(
                text = scoreText,
                color = Theme.colorScheme.primary
            )

            if (submission.pendingManualQuestionsCount > 0) {
                ExamTagBadge(
                    text = stringResource(
                        Res.string.pending_questions_count,
                        submission.pendingManualQuestionsCount
                    ),
                    color = Theme.colorScheme.tertiary
                )
            }

            if (submission.appFlavor == AppFlavor.KIDS) {
                ExamTagBadge(
                    text = stringResource(Res.string.badge_kids_version),
                    color = Theme.colorScheme.secondary
                )
            }

            val reasonBadge = submission.submissionReason.toBadgeLabelResource()
            if (reasonBadge != null) {
                ExamTagBadge(
                    text = stringResource(reasonBadge),
                    color = submission.submissionReason.toBadgeColor(Theme.colorScheme)
                )
            }

            if (submission.examResourceUrl != null &&
                submission.resourceLinkOpenedAt == null &&
                submission.resourceLinkCopiedAt == null
            ) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_resource_not_opened_badge),
                    color = Theme.colorScheme.error
                )
            }

            if (submission.resourceLinkOpenedAt != null) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_resource_opened_badge),
                    color = Theme.colorScheme.secondary
                )
            }

            if (submission.resourceLinkCopiedAt != null) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_resource_copied_badge),
                    color = Theme.colorScheme.tertiary
                )
            }
        }
    }
}

@Preview
@Composable
private fun SubmissionSummaryCardPreview() {
    Theme {
        SubmissionSummaryCard(
            submission = AdminSubmissionSummary(
                attemptId = "uuid-1",
                studentId = "user-1",
                studentName = "مارك جورج",
                studentImageUrl = null,
                submittedAt = LocalDateTime(LocalDate(2026, 11, 20), LocalTime(18, 30)),
                gradingStatus = SubmissionGradingStatus.PENDING_MANUAL_REVIEW,
                autoGradedScore = 12.0,
                manualGradedScore = null,
                totalScore = null,
                maxPossibleScore = 20.0,
                pendingManualQuestionsCount = 2,
                appFlavor = AppFlavor.ADULTS,
                submissionReason = ExamSubmissionReason.NORMAL,
                examResourceUrl = null,
                resourceLinkOpenedAt = null,
                resourceLinkCopiedAt = null
            ),
            onClick = {}
        )
    }
}
