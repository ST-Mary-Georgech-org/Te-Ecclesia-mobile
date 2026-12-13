package com.teEcclesia.materials.presentation.screen.adminStorageUsage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.formatFileSize
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.materials.domain.model.LargestAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.StorageUsage
import com.teEcclesia.materials.presentation.shared.MaterialCardShimmer
import com.teEcclesia.materials.presentation.shared.MaterialTagBadge
import com.teEcclesia.materials.presentation.shared.MaterialsErrorState
import com.teEcclesia.materials.presentation.shared.MaterialsLoadingMoreItem
import com.teEcclesia.materials.presentation.shared.toBadgeColor
import com.teEcclesia.materials.presentation.shared.toLabelResource
import com.teEcclesia.shared.domain.utils.PagedData
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_storage_usage
import teecclesia.designsystem.generated.resources.storage_largest_attachments
import teecclesia.designsystem.generated.resources.storage_quota_exceeded_banner
import teecclesia.designsystem.generated.resources.storage_usage_summary
import teecclesia.designsystem.generated.resources.storage_usage_title
import teecclesia.designsystem.generated.resources.storage_warning_banner
import kotlin.math.roundToInt

@Composable
fun AdminStorageUsageScreen(
    viewModel: AdminStorageUsageViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AdminStorageUsageContent(state = state, listener = viewModel)
}

@Composable
private fun AdminStorageUsageContent(
    state: AdminStorageUsageUiState,
    listener: AdminStorageUsageInteractionListener
) {
    val listState = rememberLazyListState()
    PaginationTrigger(
        list = state.largestAttachments,
        listState = listState,
        remainingItemsToLoadNextPage = 3,
        loadNextItems = listener::onLoadMore
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.storage_usage_title),
            onClickBack = listener::onClickBack
        )

        PullToRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = listener::onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) { MaterialCardShimmer() }
                    }
                }

                state.isError && state.usage == null -> {
                    MaterialsErrorState(
                        message = stringResource(Res.string.failed_to_load_storage_usage),
                        onRetry = listener::onRetry
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.usage?.let { usage ->
                            item(key = "storage_summary") {
                                StorageSummaryCard(usage = usage)
                            }
                        }

                        if (state.largestAttachments.isNotEmpty()) {
                            item(key = "largest_header") {
                                Text(
                                    text = stringResource(Res.string.storage_largest_attachments),
                                    style = Theme.typography.titleMedium,
                                    color = Theme.colorScheme.onBackground
                                )
                            }
                            items(
                                items = state.largestAttachments,
                                key = { it.attachmentId }
                            ) { attachment ->
                                LargestAttachmentRow(
                                    attachment = attachment,
                                    onClick = { listener.onClickAttachment(attachment) }
                                )
                            }
                        }

                        if (state.isLoadingMore) {
                            item(key = "storage_loading_more") {
                                MaterialsLoadingMoreItem()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageSummaryCard(usage: StorageUsage) {
    val barColor = when {
        usage.quotaExceeded -> Theme.colorScheme.error
        usage.warningReached -> Theme.colorScheme.tertiary
        else -> Theme.colorScheme.primary
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(
                Res.string.storage_usage_summary,
                formatFileSize(usage.usedBytes).ifBlank { "0 MB" },
                formatFileSize(usage.maxBytes),
                usage.usagePercent.roundToInt().toString()
            ),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        LinearProgressIndicator(
            progress = { (usage.usagePercent / 100.0).toFloat().coerceIn(0f, 1f) },
            color = barColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
        )

        if (usage.quotaExceeded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.error.copy(alpha = 0.12f))
                    .padding(10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.storage_quota_exceeded_banner),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.error
                )
            }
        } else if (usage.warningReached) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Theme.colorScheme.tertiary.copy(alpha = 0.14f))
                    .padding(10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.storage_warning_banner, usage.warningThresholdPercent),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun LargestAttachmentRow(
    attachment: LargestAttachment,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = attachment.attachmentTitle,
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${attachment.materialTitle} • ${attachment.levelName}",
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MaterialTagBadge(
                text = stringResource(attachment.attachmentType.toLabelResource()),
                color = attachment.attachmentType.toBadgeColor(Theme.colorScheme)
            )
            Text(
                text = formatFileSize(attachment.fileSizeBytes),
                style = Theme.typography.labelMedium,
                color = Theme.colorScheme.onBackground
            )
        }
    }
}

@Preview
@Composable
private fun AdminStorageUsageContentPreview() {
    Theme {
        val sample = LargestAttachment(
            attachmentId = 1L,
            materialId = 10L,
            materialTitle = "Video Lesson 1",
            levelId = 1L,
            levelName = "Level 1",
            attachmentTitle = "lesson1.mp4",
            attachmentType = MaterialAttachmentType.VIDEO,
            originalFileName = "lesson1.mp4",
            fileSizeBytes = 18_000_000L,
            createdAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0))
        )
        AdminStorageUsageContent(
            state = AdminStorageUsageUiState(
                isLoading = false,
                usage = StorageUsage(
                    usedBytes = 6_000_000_000L,
                    maxBytes = 7_516_192_768L,
                    usagePercent = 80.0,
                    warningThresholdPercent = 80,
                    warningReached = true,
                    quotaExceeded = false,
                    largestAttachments = PagedData(listOf(sample), 1L, true)
                ),
                largestAttachments = listOf(sample)
            ),
            listener = object : AdminStorageUsageInteractionListener {
                override fun onClickBack() = Unit
                override fun onRefresh() = Unit
                override fun onRetry() = Unit
                override fun onLoadMore() = Unit
                override fun onClickAttachment(attachment: LargestAttachment) = Unit
            }
        )
    }
}
