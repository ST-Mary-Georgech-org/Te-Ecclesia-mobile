package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import com.teEcclesia.designsystem.components.radioButton.RadioButton
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_years
import teecclesia.designsystem.generated.resources.filter_by_year_title

@Composable
fun GradebookYearFilterSheet(
    isVisible: Boolean,
    years: List<LookupResponse>,
    selectedYear: LookupResponse?,
    onSelectYear: (LookupResponse?) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss
    ) {
        GradebookYearFilterSheetContent(
            years = years,
            selectedYear = selectedYear,
            onSelectYear = onSelectYear
        )
    }
}

@Composable
fun GradebookYearFilterSheetContent(
    years: List<LookupResponse>,
    selectedYear: LookupResponse?,
    onSelectYear: (LookupResponse?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.filter_by_year_title),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "all_years") {
                YearOptionRow(
                    label = stringResource(Res.string.all_years),
                    selected = selectedYear == null,
                    onClick = { onSelectYear(null) }
                )
            }
            items(items = years, key = { it.id }) { year ->
                YearOptionRow(
                    label = year.name,
                    selected = selectedYear?.id == year.id,
                    onClick = { onSelectYear(year) }
                )
            }
        }
    }
}

@Composable
private fun YearOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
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
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            text = label,
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview
@Composable
private fun GradebookYearFilterSheetContentPreview() {
    Theme {
        GradebookYearFilterSheetContent(
            years = listOf(
                LookupResponse(1L, "السنة الأولى", emptyList()),
                LookupResponse(2L, "السنة الثانية", emptyList())
            ),
            selectedYear = null,
            onSelectYear = {}
        )
    }
}
