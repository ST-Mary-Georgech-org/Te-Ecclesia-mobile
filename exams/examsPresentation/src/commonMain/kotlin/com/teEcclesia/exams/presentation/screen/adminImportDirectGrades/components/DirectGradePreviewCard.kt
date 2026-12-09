package com.teEcclesia.exams.presentation.screen.adminImportDirectGrades.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ParsedDirectGradeImportItem
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.absent_badge
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.error_direct_grade_duplicate_code
import teecclesia.designsystem.generated.resources.existing_absent_overwrite_warning
import teecclesia.designsystem.generated.resources.existing_score_overwrite_warning
import teecclesia.designsystem.generated.resources.remove
import teecclesia.designsystem.generated.resources.row_number_badge
import teecclesia.designsystem.generated.resources.score_out_of

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DirectGradePreviewCard(
    item: ParsedDirectGradeImportItem,
    maxScore: Double,
    isDuplicateCode: Boolean,
    isValid: Boolean,
    onClickEdit: () -> Unit,
    onClickRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isValid) {
        Theme.colorScheme.outlineVariant
    } else {
        Theme.colorScheme.error
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamTagBadge(
                text = stringResource(Res.string.row_number_badge, item.rowNumber),
                color = if (isValid) Theme.colorScheme.primary else Theme.colorScheme.error
            )
            ExamTagBadge(
                text = item.studentCode,
                color = Theme.colorScheme.secondary
            )
            if (item.absent) {
                ExamTagBadge(
                    text = stringResource(Res.string.absent_badge),
                    color = Theme.colorScheme.tertiary
                )
            } else if (item.score != null) {
                ExamTagBadge(
                    text = stringResource(
                        Res.string.score_out_of,
                        item.score?.formatScore().orEmpty(),
                        maxScore.formatScore()
                    ),
                    color = Theme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.studentName ?: item.studentCode,
            style = Theme.typography.titleSmall,
            color = Theme.colorScheme.onBackground
        )

        val yearName = item.deaconsYearName
        if (!yearName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = yearName,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        val notes = item.notes
        if (!notes.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notes,
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        if (item.existingAbsent) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.existing_absent_overwrite_warning),
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.tertiary
            )
        } else if (item.existingScore != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    Res.string.existing_score_overwrite_warning,
                    item.existingScore?.formatScore().orEmpty()
                ),
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.tertiary
            )
        }

        if (isDuplicateCode) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.error_direct_grade_duplicate_code),
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.error
            )
        }

        if (item.errors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.errors.forEach { error ->
                Text(
                    text = error,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.error
                )
            }
        }

        if (item.warnings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.warnings.forEach { warning ->
                Text(
                    text = warning,
                    style = Theme.typography.labelSmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.edit),
                onClick = onClickEdit,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.remove),
                onClick = onClickRemove,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun DirectGradePreviewCardPreview() {
    Theme {
        DirectGradePreviewCard(
            item = ParsedDirectGradeImportItem(
                rowNumber = 2,
                studentId = "uuid-1",
                studentCode = "STD001",
                studentName = "كيرلس مجدي",
                deaconsYearName = "السنة الأولى",
                score = 18.5,
                absent = false,
                notes = "أداء ممتاز",
                existingScore = 17.0,
                existingAbsent = false,
                valid = true,
                errors = emptyList(),
                warnings = emptyList()
            ),
            maxScore = 20.0,
            isDuplicateCode = false,
            isValid = true,
            onClickEdit = {},
            onClickRemove = {}
        )
    }
}
