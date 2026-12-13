package com.teEcclesia.materials.presentation.screen.adminLevelMaterials

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.MaterialStatus
import com.teEcclesia.materials.presentation.shared.MaterialCardShimmer
import com.teEcclesia.materials.presentation.shared.MaterialTagBadge
import com.teEcclesia.materials.presentation.shared.MaterialsEmptyState
import com.teEcclesia.materials.presentation.shared.MaterialsErrorState
import com.teEcclesia.materials.presentation.shared.MaterialsLoadingMoreItem
import com.teEcclesia.materials.presentation.shared.toBadgeColor
import com.teEcclesia.materials.presentation.shared.toLabelResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.activity_log
import teecclesia.designsystem.generated.resources.attachments_count_badge
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.failed_to_load_materials
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.material_insights_title
import teecclesia.designsystem.generated.resources.no_materials_found
import teecclesia.designsystem.generated.resources.search_materials_hint

@Composable
fun AdminLevelMaterialsTabContentInternal(
    levelId: Long,
    levelName: String,
    modifier: Modifier = Modifier,
    viewModel: AdminLevelMaterialsViewModel = koinViewModel(
        key = "admin_materials_$levelId",
        parameters = { parametersOf(levelId, levelName) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminLevelMaterialsContent(
        state = state,
        listener = viewModel,
        modifier = modifier
    )
}

@Composable
private fun AdminLevelMaterialsContent(
    state: AdminLevelMaterialsUiState,
    listener: AdminLevelMaterialsInteractionListener,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    PaginationTrigger(
        list = state.materials,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMore
    )

    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onReload,
        modifier = modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                AppButton(
                    type = AppButtonType.Secondary,
                    size = AppButtonSize.Small,
                    text = stringResource(Res.string.activity_log),
                    onClick = listener::onClickActivityLog
                )
            }

            CustomTextField(
                value = state.searchQuery,
                onValueChange = listener::onSearchQueryChange,
                labelText = stringResource(Res.string.search_materials_hint),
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
                FilterChip(
                    selected = state.selectedStatus == null,
                    onClick = { listener.onSelectStatus(null) },
                    label = {
                        Text(
                            text = stringResource(Res.string.filter_all),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
                MaterialStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.selectedStatus == status,
                        onClick = { listener.onSelectStatus(status) },
                        label = {
                            Text(
                                text = stringResource(status.toLabelResource()),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onBackground
                            )
                        }
                    )
                }
            }

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) { MaterialCardShimmer() }
                    }
                }

                state.isError && state.materials.isEmpty() -> {
                    MaterialsErrorState(
                        message = stringResource(Res.string.failed_to_load_materials),
                        onRetry = listener::onReload,
                        modifier = Modifier.weight(1f)
                    )
                }

                state.materials.isEmpty() -> {
                    MaterialsEmptyState(
                        message = stringResource(Res.string.no_materials_found),
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = state.materials, key = { it.id }) { material ->
                            AdminMaterialCard(
                                material = material,
                                onClick = { listener.onClickMaterial(material) },
                                onClickInsights = { listener.onClickInsights(material) }
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "admin_materials_loading_more") {
                                MaterialsLoadingMoreItem()
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminMaterialCard(
    material: AdminMaterial,
    onClick: () -> Unit,
    onClickInsights: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = material.title,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            MaterialTagBadge(
                text = stringResource(material.status.toLabelResource()),
                color = material.status.toBadgeColor(Theme.colorScheme)
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            material.topicName?.let {
                MaterialTagBadge(text = it, color = Theme.colorScheme.primary)
            }
            material.lessonName?.let {
                MaterialTagBadge(text = it, color = Theme.colorScheme.secondary)
            }
            MaterialTagBadge(
                text = stringResource(Res.string.attachments_count_badge, material.attachments.size),
                color = Theme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.edit),
                onClick = onClick,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = AppButtonType.Primary,
                size = AppButtonSize.Small,
                text = stringResource(Res.string.material_insights_title),
                onClick = onClickInsights,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
private fun AdminLevelMaterialsContentPreview() {
    Theme {
        AdminLevelMaterialsContent(
            state = AdminLevelMaterialsUiState(
                levelId = 1L,
                levelName = "Level 1",
                isLoading = false,
                materials = listOf(
                    AdminMaterial(
                        id = 1L,
                        title = "Hymns Intro",
                        description = null,
                        levelId = 1L,
                        levelName = "Level 1",
                        topicId = 1L,
                        topicName = "Hymns",
                        lessonId = null,
                        lessonName = null,
                        linkedExamId = null,
                        linkedExamTitle = null,
                        targetYears = emptyList(),
                        status = MaterialStatus.PUBLISHED,
                        pinnedByAdmin = true,
                        scheduledPublishAt = null,
                        publishedAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                        archivedAt = null,
                        notifyOnPublish = true,
                        notificationSentAt = null,
                        attachments = emptyList(),
                        createdAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                        updatedAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0))
                    )
                )
            ),
            listener = object : AdminLevelMaterialsInteractionListener {
                override fun onSelectStatus(status: MaterialStatus?) = Unit
                override fun onSearchQueryChange(query: String) = Unit
                override fun onClickMaterial(material: AdminMaterial) = Unit
                override fun onClickInsights(material: AdminMaterial) = Unit
                override fun onClickActivityLog() = Unit
                override fun onClickCreateMaterial() = Unit
                override fun onReload() = Unit
                override fun onLoadMore() = Unit
            }
        )
    }
}
