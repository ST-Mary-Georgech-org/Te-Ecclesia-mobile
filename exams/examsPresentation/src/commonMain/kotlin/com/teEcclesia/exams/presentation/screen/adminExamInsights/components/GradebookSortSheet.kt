package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.presentation.screen.adminExamInsights.toLabelResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.sort_gradebook_title

@Composable
fun GradebookSortSheet(
    isVisible: Boolean,
    selectedSort: GradebookSortOption,
    onSelectSort: (GradebookSortOption) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        GradebookSortSheetContent(
            selectedSort = selectedSort,
            onSelectSort = onSelectSort
        )
    }
}

@Composable
fun GradebookSortSheetContent(
    selectedSort: GradebookSortOption,
    onSelectSort: (GradebookSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.sort_gradebook_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        GradebookSortOption.entries.forEach { option ->
            val selected = option == selectedSort
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) Theme.colorScheme.primary.copy(alpha = 0.08f) else Theme.colorScheme.surface
                    )
                    .border(
                        1.dp,
                        if (selected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectSort(option) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RadioButton(selected = selected, onClick = { onSelectSort(option) })
                Text(
                    text = stringResource(option.toLabelResource()),
                    style = Theme.typography.bodyMedium,
                    color = Theme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview
@Composable
private fun GradebookSortSheetContentPreview() {
    Theme {
        GradebookSortSheetContent(
            selectedSort = GradebookSortOption.NAME_ASC,
            onSelectSort = {}
        )
    }
}
