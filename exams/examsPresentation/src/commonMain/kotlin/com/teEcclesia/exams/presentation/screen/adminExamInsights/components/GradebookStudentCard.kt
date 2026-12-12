package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.AttemptEntrySource
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.presentation.screen.adminExamInsights.PendingDirectGradeEdit
import com.teEcclesia.exams.presentation.screen.adminExamInsights.toLabelResource
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.absent_badge
import teecclesia.designsystem.generated.resources.exam_resource_copied_badge
import teecclesia.designsystem.generated.resources.exam_resource_not_opened_badge
import teecclesia.designsystem.generated.resources.exam_resource_opened_badge
import teecclesia.designsystem.generated.resources.pending_batch_save_badge
import teecclesia.designsystem.generated.resources.result_status_failed
import teecclesia.designsystem.generated.resources.result_status_passed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradebookStudentCard(
    student: GradebookStudent,
    pendingEdit: PendingDirectGradeEdit?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (student.status) {
        GradebookStudentStatus.GRADED,
        GradebookStudentStatus.DIRECT_GRADED -> Theme.colorScheme.secondary
        GradebookStudentStatus.PENDING_MANUAL_REVIEW,
        GradebookStudentStatus.IN_PROGRESS -> Theme.colorScheme.tertiary
        GradebookStudentStatus.ABSENT -> Theme.colorScheme.error
        GradebookStudentStatus.NOT_SUBMITTED -> Theme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(
                1.dp,
                if (pendingEdit != null) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = student.studentName,
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOfNotNull(
                    student.studentCode?.takeIf { it.isNotBlank() },
                    student.deaconsYearName?.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val score = student.score
            if (pendingEdit != null) {
                val stagedText = if (pendingEdit.absent) {
                    stringResource(Res.string.absent_badge)
                } else {
                    "${pendingEdit.scoreText} / ${student.maxScore.formatScore()}"
                }
                ExamTagBadge(
                    text = stagedText,
                    color = Theme.colorScheme.primary
                )
            } else if (score != null) {
                val pct = student.percentage?.let { " (${it.formatScore()}%)" }.orEmpty()
                Text(
                    text = "${score.formatScore()} / ${student.maxScore.formatScore()}$pct",
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.primary
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(student.status.toLabelResource()),
                color = statusColor
            )

            val passed = student.passed
            if (pendingEdit != null) {
                ExamTagBadge(
                    text = stringResource(Res.string.pending_batch_save_badge),
                    color = Theme.colorScheme.primary
                )
            } else if (passed != null) {
                ExamTagBadge(
                    text = stringResource(
                        if (passed) Res.string.result_status_passed else Res.string.result_status_failed
                    ),
                    color = if (passed) Theme.colorScheme.secondary else Theme.colorScheme.error
                )
            }

            if (student.examResourceUrl != null &&
                student.resourceLinkOpenedAt == null &&
                student.resourceLinkCopiedAt == null
            ) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_resource_not_opened_badge),
                    color = Theme.colorScheme.error
                )
            }

            if (student.resourceLinkOpenedAt != null) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_resource_opened_badge),
                    color = Theme.colorScheme.secondary
                )
            }

            if (student.resourceLinkCopiedAt != null) {
                ExamTagBadge(
                    text = stringResource(Res.string.exam_resource_copied_badge),
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        val notes = pendingEdit?.notes?.takeIf { it.isNotBlank() } ?: student.graderNotes?.takeIf { it.isNotBlank() }
        if (notes != null) {
            Text(
                text = notes,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun GradebookStudentCardPreview() {
    Theme {
        GradebookStudentCard(
            student = GradebookStudent(
                studentId = "1",
                studentName = "كيرلس مجدي",
                studentCode = "DS-204",
                deaconsYearName = "السنة الثانية",
                status = GradebookStudentStatus.DIRECT_GRADED,
                attemptId = "att-1",
                entrySource = AttemptEntrySource.DIRECT_GRADE,
                score = 18.0,
                maxScore = 20.0,
                percentage = 90.0,
                passed = true,
                graderNotes = "أداء ممتاز",
                submittedAt = null,
                gradedAt = null,
                gradedByName = "أ. مينا",
                examResourceUrl = null,
                resourceLinkOpenedAt = null,
                resourceLinkCopiedAt = null
            ),
            pendingEdit = null,
            onClick = {}
        )
    }
}
