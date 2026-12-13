package com.teEcclesia.exams.presentation.screen.adminExamManagers.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamManager
import com.teEcclesia.exams.presentation.shared.components.LabeledToggleRow
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.can_manage_all_exam_levels_label
import teecclesia.designsystem.generated.resources.can_manage_exams_label
import teecclesia.designsystem.generated.resources.can_manage_materials_label
import teecclesia.designsystem.generated.resources.cancel
import teecclesia.designsystem.generated.resources.edit_exam_manager_permissions
import teecclesia.designsystem.generated.resources.error_exam_manager_levels_required
import teecclesia.designsystem.generated.resources.failed_to_load_levels
import teecclesia.designsystem.generated.resources.retry
import teecclesia.designsystem.generated.resources.save_changes
import teecclesia.designsystem.generated.resources.select_responsible_exam_levels

@Composable
fun EditExamManagerPermissionsSheet(
    manager: ExamManager?,
    canManageExams: Boolean,
    canManageMaterials: Boolean,
    canManageAllLevels: Boolean,
    selectedLevelIds: Set<Long>,
    availableLevels: List<LookupResponse>,
    isLoadingLevels: Boolean,
    isLevelsError: Boolean,
    isSaving: Boolean,
    isSaveEnabled: Boolean,
    showLevelsRequiredError: Boolean,
    onCanManageExamsChange: (Boolean) -> Unit,
    onCanManageMaterialsChange: (Boolean) -> Unit,
    onCanManageAllLevelsChange: (Boolean) -> Unit,
    onToggleLevel: (LookupResponse) -> Unit,
    onRetryLoadLevels: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = manager != null,
        onDismiss = onDismiss,
        canSwipeToDismiss = !isSaving
    ) {
        if (manager != null) {
            EditExamManagerPermissionsSheetContent(
                manager = manager,
                canManageExams = canManageExams,
                canManageMaterials = canManageMaterials,
                canManageAllLevels = canManageAllLevels,
                selectedLevelIds = selectedLevelIds,
                availableLevels = availableLevels,
                isLoadingLevels = isLoadingLevels,
                isLevelsError = isLevelsError,
                isSaving = isSaving,
                isSaveEnabled = isSaveEnabled,
                showLevelsRequiredError = showLevelsRequiredError,
                onCanManageExamsChange = onCanManageExamsChange,
                onCanManageMaterialsChange = onCanManageMaterialsChange,
                onCanManageAllLevelsChange = onCanManageAllLevelsChange,
                onToggleLevel = onToggleLevel,
                onRetryLoadLevels = onRetryLoadLevels,
                onSave = onSave,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
fun EditExamManagerPermissionsSheetContent(
    manager: ExamManager,
    canManageExams: Boolean,
    canManageMaterials: Boolean,
    canManageAllLevels: Boolean,
    selectedLevelIds: Set<Long>,
    availableLevels: List<LookupResponse>,
    isLoadingLevels: Boolean,
    isLevelsError: Boolean,
    isSaving: Boolean,
    isSaveEnabled: Boolean,
    showLevelsRequiredError: Boolean,
    onCanManageExamsChange: (Boolean) -> Unit,
    onCanManageMaterialsChange: (Boolean) -> Unit,
    onCanManageAllLevelsChange: (Boolean) -> Unit,
    onToggleLevel: (LookupResponse) -> Unit,
    onRetryLoadLevels: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.edit_exam_manager_permissions),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = manager.fullName.ifBlank { manager.displayName },
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.primary
            )
            val subtitle = listOfNotNull(
                manager.code?.takeIf { it.isNotBlank() },
                manager.phone.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
        }

        LabeledToggleRow(
            label = stringResource(Res.string.can_manage_exams_label),
            checked = canManageExams,
            onCheckedChange = onCanManageExamsChange
        )

        LabeledToggleRow(
            label = stringResource(Res.string.can_manage_materials_label),
            checked = canManageMaterials,
            onCheckedChange = onCanManageMaterialsChange
        )

        if (canManageExams || canManageMaterials) {
            LabeledToggleRow(
                label = stringResource(Res.string.can_manage_all_exam_levels_label),
                checked = canManageAllLevels,
                onCheckedChange = onCanManageAllLevelsChange
            )

            if (!canManageAllLevels) {
                Text(
                    text = stringResource(Res.string.select_responsible_exam_levels),
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground
                )

                when {
                    isLoadingLevels -> {
                        repeat(3) {
                            ExamManagerCardShimmer()
                        }
                    }

                    isLevelsError -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.failed_to_load_levels),
                                style = Theme.typography.bodyMedium,
                                color = Theme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            AppButton(
                                type = AppButtonType.Secondary,
                                text = stringResource(Res.string.retry),
                                onClick = onRetryLoadLevels
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(items = availableLevels, key = { it.id }) { level ->
                                val isSelected = level.id in selectedLevelIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) {
                                                Theme.colorScheme.primary.copy(alpha = 0.08f)
                                            } else {
                                                Theme.colorScheme.surface
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) {
                                                Theme.colorScheme.primary
                                            } else {
                                                Theme.colorScheme.outlineVariant
                                            },
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onToggleLevel(level) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { onToggleLevel(level) }
                                    )
                                    Text(
                                        text = level.name,
                                        style = Theme.typography.bodyMedium,
                                        color = Theme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                if (showLevelsRequiredError) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Theme.colorScheme.error.copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.error_exam_manager_levels_required),
                            style = Theme.typography.bodySmall,
                            color = Theme.colorScheme.error
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                text = stringResource(Res.string.cancel),
                onClick = onDismiss,
                state = if (isSaving) AppButtonState.Disabled else AppButtonState.Enabled,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                text = stringResource(Res.string.save_changes),
                onClick = onSave,
                state = when {
                    isSaving -> AppButtonState.Loading
                    isSaveEnabled -> AppButtonState.Enabled
                    else -> AppButtonState.Disabled
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun EditExamManagerPermissionsSheetContentPreview() {
    Theme {
        EditExamManagerPermissionsSheetContent(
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
                responsibleDeaconsSchoolLevels = emptyList()
            ),
            canManageExams = true,
            canManageMaterials = true,
            canManageAllLevels = false,
            selectedLevelIds = setOf(1L),
            availableLevels = listOf(
                LookupResponse(1L, "المستوى الأول", emptyList()),
                LookupResponse(2L, "المستوى الثاني", emptyList())
            ),
            isLoadingLevels = false,
            isLevelsError = false,
            isSaving = false,
            isSaveEnabled = true,
            showLevelsRequiredError = false,
            onCanManageExamsChange = {},
            onCanManageMaterialsChange = {},
            onCanManageAllLevelsChange = {},
            onToggleLevel = {},
            onRetryLoadLevels = {},
            onSave = {},
            onDismiss = {}
        )
    }
}
