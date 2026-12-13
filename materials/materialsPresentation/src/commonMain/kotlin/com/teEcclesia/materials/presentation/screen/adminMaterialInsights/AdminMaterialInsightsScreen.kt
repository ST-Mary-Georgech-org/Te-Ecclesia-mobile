package com.teEcclesia.materials.presentation.screen.adminMaterialInsights

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppSegmentedControl
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.util.extentions.format
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.AttachmentInsight
import com.teEcclesia.materials.domain.model.MaterialActivityLog
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialInsightsOverview
import com.teEcclesia.materials.domain.model.MaterialStudentFilterStatus
import com.teEcclesia.materials.domain.model.MaterialStudentInsight
import com.teEcclesia.materials.presentation.shared.MaterialCardShimmer
import com.teEcclesia.materials.presentation.shared.MaterialTagBadge
import com.teEcclesia.materials.presentation.shared.MaterialsEmptyState
import com.teEcclesia.materials.presentation.shared.MaterialsErrorState
import com.teEcclesia.materials.presentation.shared.MaterialsLoadingMoreItem
import com.teEcclesia.materials.presentation.shared.toBadgeColor
import com.teEcclesia.materials.presentation.shared.toLabelResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_activity_log
import teecclesia.designsystem.generated.resources.failed_to_load_insights
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.insights_attachment_stats
import teecclesia.designsystem.generated.resources.insights_eligible_students
import teecclesia.designsystem.generated.resources.insights_link_clicks
import teecclesia.designsystem.generated.resources.insights_per_attachment
import teecclesia.designsystem.generated.resources.insights_studied_count
import teecclesia.designsystem.generated.resources.insights_total_downloads
import teecclesia.designsystem.generated.resources.insights_total_opens
import teecclesia.designsystem.generated.resources.insights_unique_viewers
import teecclesia.designsystem.generated.resources.no_activity_logs
import teecclesia.designsystem.generated.resources.no_students_found
import teecclesia.designsystem.generated.resources.search_students_hint
import teecclesia.designsystem.generated.resources.select_year
import teecclesia.designsystem.generated.resources.student_filter_bookmarked
import teecclesia.designsystem.generated.resources.student_filter_not_opened
import teecclesia.designsystem.generated.resources.student_filter_opened
import teecclesia.designsystem.generated.resources.studied_badge
import kotlin.math.roundToInt

@Composable
fun AdminMaterialInsightsScreen(
    materialId: Long,
    materialTitle: String,
    viewModel: AdminMaterialInsightsViewModel = koinViewModel(
        parameters = { parametersOf(materialId, materialTitle) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminMaterialInsightsContent(state = state, listener = viewModel)
}

@Composable
private fun AdminMaterialInsightsContent(
    state: AdminMaterialInsightsUiState,
    listener: AdminMaterialInsightsInteractionListener
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = state.materialTitle,
            onClickBack = listener::onClickBack
        )

        AppSegmentedControl(
            options = InsightsTab.entries,
            selectedOption = state.selectedTab,
            onOptionSelected = listener::onSelectTab,
            getName = InsightsTab::toLabelResource,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        )

        when (state.selectedTab) {
            InsightsTab.OVERVIEW -> OverviewTabContent(
                overview = state.overview,
                isLoading = state.isLoadingOverview,
                isError = state.isOverviewError,
                onRetry = listener::onRetryOverview,
                modifier = Modifier.weight(1f)
            )

            InsightsTab.STUDENTS -> StudentsTabContent(
                state = state,
                listener = listener,
                modifier = Modifier.weight(1f)
            )

            InsightsTab.ACTIVITY -> ActivityTabContent(
                logs = state.activityLogs,
                isLoading = state.isLoadingActivity,
                isLoadingMore = state.isLoadingMoreActivity,
                isError = state.isActivityError,
                onLoadMore = listener::onLoadMoreActivity,
                onRetry = listener::onRetryActivity,
                modifier = Modifier.weight(1f)
            )
        }
    }

    BottomSheet(
        isVisible = state.isYearSheetVisible,
        onDismiss = listener::onDismissYearSheet
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(Res.string.select_year),
                style = Theme.typography.titleLarge,
                color = Theme.colorScheme.onBackground
            )
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "all_years") {
                    YearOptionRow(
                        label = stringResource(Res.string.filter_all),
                        isSelected = state.selectedYear == null,
                        onClick = { listener.onSelectYear(null) }
                    )
                }
                items(items = state.availableYears, key = { it.id }) { year ->
                    YearOptionRow(
                        label = year.name,
                        isSelected = state.selectedYear?.id == year.id,
                        onClick = { listener.onSelectYear(year) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewTabContent(
    overview: MaterialInsightsOverview?,
    isLoading: Boolean,
    isError: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(4) { MaterialCardShimmer() }
            }
        }

        isError || overview == null -> {
            MaterialsErrorState(
                message = stringResource(Res.string.failed_to_load_insights),
                onRetry = onRetry,
                modifier = modifier
            )
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "stats_row_1") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InsightStatCard(
                            label = stringResource(Res.string.insights_eligible_students),
                            value = overview.eligibleStudentsCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        InsightStatCard(
                            label = stringResource(Res.string.insights_unique_viewers),
                            value = overview.uniqueViewers.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item(key = "stats_row_2") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InsightStatCard(
                            label = stringResource(Res.string.insights_total_opens),
                            value = overview.totalOpens.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        InsightStatCard(
                            label = stringResource(Res.string.insights_total_downloads),
                            value = overview.totalDownloads.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item(key = "stats_row_3") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InsightStatCard(
                            label = stringResource(Res.string.insights_studied_count),
                            value = "${overview.studiedCount} (${overview.studiedPercent.roundToInt()}%)",
                            modifier = Modifier.weight(1f)
                        )
                        InsightStatCard(
                            label = stringResource(Res.string.insights_link_clicks),
                            value = overview.totalLinkClicks.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (overview.attachments.isNotEmpty()) {
                    item(key = "attachments_header") {
                        Text(
                            text = stringResource(Res.string.insights_per_attachment),
                            style = Theme.typography.titleMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                    items(items = overview.attachments, key = { it.attachmentId }) { att ->
                        AttachmentInsightCard(att)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = label, style = Theme.typography.bodySmall, color = Theme.colorScheme.onSurfaceVariant)
        Text(text = value, style = Theme.typography.titleLarge, color = Theme.colorScheme.primary)
    }
}

@Composable
private fun AttachmentInsightCard(insight: AttachmentInsight) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = insight.title,
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            MaterialTagBadge(
                text = stringResource(insight.attachmentType.toLabelResource()),
                color = insight.attachmentType.toBadgeColor(Theme.colorScheme)
            )
        }
        Text(
            text = stringResource(
                Res.string.insights_attachment_stats,
                insight.uniqueViewers,
                insight.totalOpens,
                insight.totalDownloads
            ),
            style = Theme.typography.bodySmall,
            color = Theme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StudentsTabContent(
    state: AdminMaterialInsightsUiState,
    listener: AdminMaterialInsightsInteractionListener,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    PaginationTrigger(
        list = state.students,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMoreStudents
    )

    Column(modifier = modifier.fillMaxWidth()) {
        CustomTextField(
            value = state.studentSearchQuery,
            onValueChange = listener::onStudentSearchChange,
            labelText = stringResource(Res.string.search_students_hint),
            leadingIcon = painterResource(Res.drawable.ic_search),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.availableYears.isNotEmpty()) {
                FilterChip(
                    selected = state.selectedYear != null,
                    onClick = listener::onClickYearFilter,
                    label = {
                        Text(
                            text = state.selectedYear?.name ?: stringResource(Res.string.filter_all),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
            }
            MaterialStudentFilterStatus.entries
                .filterNot { it == MaterialStudentFilterStatus.BOOKMARKED }
                .forEach { status ->
                FilterChip(
                    selected = state.selectedStudentStatus == status,
                    onClick = { listener.onSelectStudentStatus(status) },
                    label = {
                        Text(
                            text = stringResource(status.toFilterLabelResource()),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
            }
        }

        when {
            state.isLoadingStudents -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(5) { MaterialCardShimmer() }
                }
            }

            state.isStudentsError && state.students.isEmpty() -> {
                MaterialsErrorState(
                    message = stringResource(Res.string.failed_to_load_insights),
                    onRetry = listener::onRetryStudents,
                    modifier = Modifier.weight(1f)
                )
            }

            state.students.isEmpty() -> {
                MaterialsEmptyState(
                    message = stringResource(Res.string.no_students_found),
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = state.students, key = { it.userId }) { student ->
                        StudentInsightRow(student)
                    }
                    if (state.isLoadingMoreStudents) {
                        item(key = "students_loading_more") {
                            MaterialsLoadingMoreItem()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentInsightRow(student: MaterialStudentInsight) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = student.fullName.ifBlank { student.displayName },
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            if (student.studied) {
                MaterialTagBadge(
                    text = stringResource(Res.string.studied_badge),
                    color = Theme.colorScheme.primary
                )
            }
        }
        val subtitle = listOfNotNull(student.code, student.yearName).joinToString(" • ")
        if (subtitle.isNotBlank()) {
            Text(text = subtitle, style = Theme.typography.bodySmall, color = Theme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ActivityTabContent(
    logs: List<MaterialActivityLog>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    isError: Boolean,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    PaginationTrigger(
        list = logs,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = onLoadMore
    )

    when {
        isLoading -> {
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(5) { MaterialCardShimmer() }
            }
        }

        isError && logs.isEmpty() -> {
            MaterialsErrorState(
                message = stringResource(Res.string.failed_to_load_activity_log),
                onRetry = onRetry,
                modifier = modifier
            )
        }

        logs.isEmpty() -> {
            MaterialsEmptyState(
                message = stringResource(Res.string.no_activity_logs),
                modifier = modifier
            )
        }

        else -> {
            LazyColumn(
                state = listState,
                modifier = modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = logs, key = { it.id }) { log ->
                    ActivityLogCard(log)
                }
                if (isLoadingMore) {
                    item(key = "activity_loading_more") {
                        MaterialsLoadingMoreItem()
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityLogCard(log: MaterialActivityLog) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = log.actorName,
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            MaterialTagBadge(
                text = stringResource(log.action.toLabelResource()),
                color = Theme.colorScheme.primary
            )
        }
        Text(
            text = log.materialTitle,
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onBackground
        )
        log.details?.takeIf { it.isNotBlank() }?.let {
            Text(text = it, style = Theme.typography.bodySmall, color = Theme.colorScheme.onSurfaceVariant)
        }
        Text(
            text = log.createdAt.format(),
            style = Theme.typography.labelSmall,
            color = Theme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun YearOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) Theme.colorScheme.primary.copy(alpha = 0.12f)
                else Theme.colorScheme.surface
            )
            .border(
                1.dp,
                if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outlineVariant,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onBackground
        )
    }
}

private fun MaterialStudentFilterStatus.toFilterLabelResource(): StringResource = when (this) {
    MaterialStudentFilterStatus.ALL -> Res.string.filter_all
    MaterialStudentFilterStatus.OPENED -> Res.string.student_filter_opened
    MaterialStudentFilterStatus.NOT_OPENED -> Res.string.student_filter_not_opened
    MaterialStudentFilterStatus.STUDIED -> Res.string.studied_badge
    MaterialStudentFilterStatus.BOOKMARKED -> Res.string.student_filter_bookmarked
}

@Preview
@Composable
private fun AdminMaterialInsightsContentPreview() {
    Theme {
        AdminMaterialInsightsContent(
            state = AdminMaterialInsightsUiState(
                materialId = 1L,
                materialTitle = "Agpeya Intro",
                isLoadingOverview = false,
                overview = MaterialInsightsOverview(
                    materialId = 1L,
                    materialTitle = "Agpeya Intro",
                    eligibleStudentsCount = 40L,
                    uniqueViewers = 28L,
                    totalOpens = 55L,
                    uniqueDownloaders = 15L,
                    totalDownloads = 20L,
                    totalLinkClicks = 10L,
                    studiedCount = 18L,
                    studiedPercent = 45.0,
                    attachments = listOf(
                        AttachmentInsight(1L, "Guide.pdf", MaterialAttachmentType.PDF, 25L, 40L, 15L, 20L)
                    )
                )
            ),
            listener = object : AdminMaterialInsightsInteractionListener {
                override fun onClickBack() = Unit
                override fun onSelectTab(tab: InsightsTab) = Unit
                override fun onRetryOverview() = Unit
                override fun onStudentSearchChange(query: String) = Unit
                override fun onSelectStudentStatus(status: MaterialStudentFilterStatus) = Unit
                override fun onClickYearFilter() = Unit
                override fun onSelectYear(year: LookupResponse?) = Unit
                override fun onDismissYearSheet() = Unit
                override fun onLoadMoreStudents() = Unit
                override fun onRetryStudents() = Unit
                override fun onLoadMoreActivity() = Unit
                override fun onRetryActivity() = Unit
            }
        )
    }
}
