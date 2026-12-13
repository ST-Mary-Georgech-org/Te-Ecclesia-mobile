package com.teEcclesia.exams.presentation.screen.adminExamManagers.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.exams.domain.model.ExamManagerLevelSummary
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_exam_levels_badge
import teecclesia.designsystem.generated.resources.ic_edit
import teecclesia.designsystem.generated.resources.no_exam_levels_assigned

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamManagerCard(
    manager: ExamManager,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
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
                    text = manager.fullName.ifBlank { manager.displayName },
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = listOfNotNull(
                    manager.code?.takeIf { it.isNotBlank() },
                    manager.phone.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                painter = painterResource(Res.drawable.ic_edit),
                contentDescription = null,
                tint = Theme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        if (manager.canManageExams || manager.canManageMaterials) {
            if (manager.canManageAllExamLevels) {
                ExamTagBadge(
                    text = stringResource(Res.string.all_exam_levels_badge),
                    color = Theme.colorScheme.primary
                )
            } else if (manager.responsibleDeaconsSchoolLevels.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    manager.responsibleDeaconsSchoolLevels.forEach { level ->
                        ExamTagBadge(
                            text = level.name,
                            color = Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(Res.string.no_exam_levels_assigned),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.error
                )
            }
        }
    }
}

@Preview
@Composable
private fun ExamManagerCardPreview() {
    Theme {
        ExamManagerCard(
            manager = ExamManager(
                userId = "1",
                code = "KH-104",
                displayName = "مينا سمير",
                fullName = "مينا سمير فؤاد",
                phone = "01234567890",
                email = null,
                imageUrl = null,
                canManageExams = true,
                canManageMaterials = true,
                canManageAllExamLevels = false,
                responsibleDeaconsSchoolLevels = listOf(
                    ExamManagerLevelSummary(1L, "المستوى الأول"),
                    ExamManagerLevelSummary(2L, "المستوى الثاني")
                )
            ),
            onClick = {}
        )
    }
}
