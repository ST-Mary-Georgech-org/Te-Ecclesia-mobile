package com.teEcclesia.materials.presentation.screen.myMaterials

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.chips.FilterChip
import com.teEcclesia.designsystem.components.header.ScreenHeader
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.indicator.LinearProgressIndicator
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.sheet.BottomSheet
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.StudentMaterialProgress
import com.teEcclesia.materials.domain.model.StudentMaterialSummary
import com.teEcclesia.materials.domain.model.TopicProgress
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
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.all_attachment_types
import teecclesia.designsystem.generated.resources.all_lessons
import teecclesia.designsystem.generated.resources.all_topics
import teecclesia.designsystem.generated.resources.attachments_count_badge
import teecclesia.designsystem.generated.resources.bookmark_material
import teecclesia.designsystem.generated.resources.bookmarked_material
import teecclesia.designsystem.generated.resources.failed_to_load_materials
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.filter_attachment_type
import teecclesia.designsystem.generated.resources.filter_bookmarked
import teecclesia.designsystem.generated.resources.filter_offline
import teecclesia.designsystem.generated.resources.filter_unstudied
import teecclesia.designsystem.generated.resources.ic_chevron_down
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.lessons
import teecclesia.designsystem.generated.resources.linked_exam_label
import teecclesia.designsystem.generated.resources.mark_as_studied
import teecclesia.designsystem.generated.resources.marked_as_studied
import teecclesia.designsystem.generated.resources.materials_tab_title
import teecclesia.designsystem.generated.resources.no_materials_found
import teecclesia.designsystem.generated.resources.offline_mode_banner
import teecclesia.designsystem.generated.resources.offline_ready_badge
import teecclesia.designsystem.generated.resources.search_materials_hint
import teecclesia.designsystem.generated.resources.select_level
import teecclesia.designsystem.generated.resources.study_progress_summary
import teecclesia.designsystem.generated.resources.study_progress_title
import teecclesia.designsystem.generated.resources.study_progress_topic_summary
import teecclesia.designsystem.generated.resources.topics
import kotlin.math.roundToInt

@Composable
fun MyMaterialsScreen(
    viewModel: MyMaterialsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.materials_tab_title)
        )
        MyMaterialsBody(
            state = state,
            listener = viewModel,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MyMaterialsTabContentInternal(
    modifier: Modifier = Modifier,
    viewModel: MyMaterialsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MyMaterialsBody(
        state = state,
        listener = viewModel,
        modifier = modifier
    )
}

@Composable
private fun MyMaterialsBody(
    state: MyMaterialsUiState,
    listener: MyMaterialsInteractionListener,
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
            if (state.isOfflineMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Theme.colorScheme.tertiary.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.offline_mode_banner),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.tertiary
                    )
                }
            }

            if (state.availableLevels.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Theme.colorScheme.surface)
                        .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable(onClick = listener::onClickLevelFilter)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.selectedLevel?.name ?: stringResource(Res.string.select_level),
                        style = Theme.typography.titleSmall,
                        color = Theme.colorScheme.onBackground
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = Theme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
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
                    selected = !state.hasActiveFilters(),
                    onClick = listener::onSelectAllFilter,
                    label = {
                        Text(
                            text = stringResource(Res.string.filter_all),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
                FilterChip(
                    selected = state.bookmarkedOnly,
                    onClick = listener::onToggleBookmarkedOnly,
                    label = {
                        Text(
                            text = stringResource(Res.string.filter_bookmarked),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
                FilterChip(
                    selected = state.unstudiedOnly,
                    onClick = listener::onToggleUnstudiedOnly,
                    label = {
                        Text(
                            text = stringResource(Res.string.filter_unstudied),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
                FilterChip(
                    selected = state.offlineOnly,
                    onClick = listener::onToggleOfflineOnly,
                    label = {
                        Text(
                            text = stringResource(Res.string.filter_offline),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
                if (state.topics.isNotEmpty()) {
                    FilterChip(
                        selected = state.selectedTopic != null,
                        onClick = listener::onClickTopicFilter,
                        label = {
                            Text(
                                text = state.selectedTopic?.name ?: stringResource(Res.string.topics),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onBackground
                            )
                        }
                    )
                }
                if (state.selectedTopic != null && state.selectedTopic.lessons.isNotEmpty()) {
                    FilterChip(
                        selected = state.selectedLesson != null,
                        onClick = listener::onClickLessonFilter,
                        label = {
                            Text(
                                text = state.selectedLesson?.let { it.title ?: "#${it.lessonNumber}" }
                                    ?: stringResource(Res.string.lessons),
                                style = Theme.typography.labelMedium,
                                color = Theme.colorScheme.onBackground
                            )
                        }
                    )
                }
                FilterChip(
                    selected = state.selectedAttachmentType != null,
                    onClick = listener::onClickTypeFilter,
                    label = {
                        Text(
                            text = state.selectedAttachmentType?.let { stringResource(it.toLabelResource()) }
                                ?: stringResource(Res.string.filter_attachment_type),
                            style = Theme.typography.labelMedium,
                            color = Theme.colorScheme.onBackground
                        )
                    }
                )
            }

            when {
                state.isLoading -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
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
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.progress?.takeIf { it.totalMaterials > 0 }?.let { progress ->
                            item(key = "study_progress_card") {
                                StudyProgressCard(progress = progress)
                            }
                        }

                        items(items = state.materials, key = { it.id }) { material ->
                            StudentMaterialCard(
                                material = material,
                                isTogglingStudied = material.id in state.togglingStudiedIds,
                                isTogglingBookmark = material.id in state.togglingBookmarkIds,
                                onClick = { listener.onClickMaterial(material) },
                                onToggleStudied = { listener.onToggleStudied(material) },
                                onToggleBookmark = { listener.onToggleBookmark(material) }
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "loading_more_materials") {
                                MaterialsLoadingMoreItem()
                            }
                        }
                    }
                }
            }
        }
    }

    BottomSheet(
        isVisible = state.isLevelSheetVisible,
        onDismiss = listener::onDismissLevelSheet
    ) {
        SimpleLookupPickerContent(
            title = stringResource(Res.string.select_level),
            items = state.availableLevels,
            selectedId = state.selectedLevel?.id,
            nullOptionLabel = null,
            onSelect = { level -> if (level != null) listener.onSelectLevel(level) }
        )
    }

    BottomSheet(
        isVisible = state.isTopicSheetVisible,
        onDismiss = listener::onDismissTopicSheet
    ) {
        SimpleTopicPickerContent(
            title = stringResource(Res.string.topics),
            topics = state.topics,
            selectedTopicId = state.selectedTopic?.id,
            onSelectTopic = listener::onSelectTopic
        )
    }

    BottomSheet(
        isVisible = state.isLessonSheetVisible,
        onDismiss = listener::onDismissLessonSheet
    ) {
        SimpleLessonPickerContent(
            title = stringResource(Res.string.lessons),
            lessons = state.selectedTopic?.lessons.orEmpty(),
            selectedLessonId = state.selectedLesson?.id,
            onSelectLesson = listener::onSelectLesson
        )
    }

    BottomSheet(
        isVisible = state.isTypeSheetVisible,
        onDismiss = listener::onDismissTypeSheet
    ) {
        AttachmentTypePickerContent(
            selectedType = state.selectedAttachmentType,
            onSelectType = listener::onSelectType
        )
    }
}

@Composable
private fun StudyProgressCard(
    progress: StudentMaterialProgress,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.study_progress_title),
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground
            )
            Text(
                text = stringResource(
                    Res.string.study_progress_summary,
                    progress.studiedMaterials,
                    progress.totalMaterials,
                    progress.progressPercent.roundToInt().toString()
                ),
                style = Theme.typography.labelMedium,
                color = Theme.colorScheme.primary
            )
        }

        LinearProgressIndicator(
            progress = { (progress.progressPercent / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )

        if (progress.topics.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                progress.topics.take(4).forEach { topic ->
                    TopicProgressRow(topic = topic)
                }
            }
        }
    }
}

@Composable
private fun TopicProgressRow(
    topic: TopicProgress
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = topic.topicName ?: stringResource(Res.string.filter_all),
                style = Theme.typography.bodySmall,
                color = Theme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(
                    Res.string.study_progress_topic_summary,
                    topic.studiedCount,
                    topic.totalCount
                ),
                style = Theme.typography.labelSmall,
                color = Theme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (topic.progressPercent / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentMaterialCard(
    material: StudentMaterialSummary,
    isTogglingStudied: Boolean,
    isTogglingBookmark: Boolean,
    onClick: () -> Unit,
    onToggleStudied: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasOffline = material.attachments.any { it.isAvailableOffline }
    Column(
        modifier = modifier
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
        }

        material.description?.takeIf { it.isNotBlank() }?.let { desc ->
            Text(
                text = desc,
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
            material.attachments
                .map { it.attachmentType }
                .distinct()
                .forEach { type ->
                    MaterialTagBadge(
                        text = stringResource(type.toLabelResource()),
                        color = type.toBadgeColor(Theme.colorScheme)
                    )
                }
            if (material.attachments.isNotEmpty()) {
                MaterialTagBadge(
                    text = stringResource(Res.string.attachments_count_badge, material.attachments.size),
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
            if (hasOffline) {
                MaterialTagBadge(
                    text = stringResource(Res.string.offline_ready_badge),
                    color = Theme.colorScheme.primary
                )
            }
            if (material.linkedExamTitle != null) {
                MaterialTagBadge(
                    text = stringResource(Res.string.linked_exam_label),
                    color = Theme.colorScheme.tertiary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                type = if (material.studied) AppButtonType.Primary else AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(
                    if (material.studied) Res.string.marked_as_studied else Res.string.mark_as_studied
                ),
                state = if (isTogglingStudied) AppButtonState.Loading else AppButtonState.Enabled,
                onClick = onToggleStudied,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                type = if (material.bookmarked) AppButtonType.Primary else AppButtonType.Secondary,
                size = AppButtonSize.Small,
                text = stringResource(
                    if (material.bookmarked) Res.string.bookmarked_material else Res.string.bookmark_material
                ),
                state = if (isTogglingBookmark) AppButtonState.Loading else AppButtonState.Enabled,
                onClick = onToggleBookmark,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SimpleLookupPickerContent(
    title: String,
    items: List<LookupResponse>,
    selectedId: Long?,
    nullOptionLabel: String?,
    onSelect: (LookupResponse?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, style = Theme.typography.titleLarge, color = Theme.colorScheme.onBackground)
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (nullOptionLabel != null) {
                item(key = "all_null") {
                    SheetOptionRow(
                        label = nullOptionLabel,
                        isSelected = selectedId == null,
                        onClick = { onSelect(null) }
                    )
                }
            }
            items(items = items, key = { it.id }) { item ->
                SheetOptionRow(
                    label = item.name,
                    isSelected = item.id == selectedId,
                    onClick = { onSelect(item) }
                )
            }
        }
    }
}

@Composable
private fun SimpleTopicPickerContent(
    title: String,
    topics: List<QuestionTopic>,
    selectedTopicId: Long?,
    onSelectTopic: (QuestionTopic?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, style = Theme.typography.titleLarge, color = Theme.colorScheme.onBackground)
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "all_topics") {
                SheetOptionRow(
                    label = stringResource(Res.string.all_topics),
                    isSelected = selectedTopicId == null,
                    onClick = { onSelectTopic(null) }
                )
            }
            items(items = topics, key = { it.id }) { topic ->
                SheetOptionRow(
                    label = topic.name,
                    isSelected = topic.id == selectedTopicId,
                    onClick = { onSelectTopic(topic) }
                )
            }
        }
    }
}

@Composable
private fun SimpleLessonPickerContent(
    title: String,
    lessons: List<QuestionTopicLesson>,
    selectedLessonId: Long?,
    onSelectLesson: (QuestionTopicLesson?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, style = Theme.typography.titleLarge, color = Theme.colorScheme.onBackground)
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "all_lessons") {
                SheetOptionRow(
                    label = stringResource(Res.string.all_lessons),
                    isSelected = selectedLessonId == null,
                    onClick = { onSelectLesson(null) }
                )
            }
            items(items = lessons, key = { it.id }) { lesson ->
                SheetOptionRow(
                    label = lesson.title ?: "#${lesson.lessonNumber}",
                    isSelected = lesson.id == selectedLessonId,
                    onClick = { onSelectLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun AttachmentTypePickerContent(
    selectedType: MaterialAttachmentType?,
    onSelectType: (MaterialAttachmentType?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.filter_attachment_type),
            style = Theme.typography.titleLarge,
            color = Theme.colorScheme.onBackground
        )
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "all_types") {
                SheetOptionRow(
                    label = stringResource(Res.string.all_attachment_types),
                    isSelected = selectedType == null,
                    onClick = { onSelectType(null) }
                )
            }
            items(items = MaterialAttachmentType.entries, key = { it.name }) { type ->
                SheetOptionRow(
                    label = stringResource(type.toLabelResource()),
                    isSelected = type == selectedType,
                    onClick = { onSelectType(type) }
                )
            }
        }
    }
}

@Composable
private fun SheetOptionRow(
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
            style = Theme.typography.bodyLarge,
            color = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.onBackground
        )
    }
}

@Preview
@Composable
private fun MyMaterialsBodyPreview() {
    Theme {
        MyMaterialsBody(
            state = MyMaterialsUiState(
                isLoading = false,
                progress = StudentMaterialProgress(
                    totalMaterials = 5,
                    studiedMaterials = 3,
                    progressPercent = 60.0,
                    topics = listOf(TopicProgress(1L, "Hymns", 3, 2, 66.6))
                ),
                materials = listOf(
                    StudentMaterialSummary(
                        id = 1L,
                        title = "Introduction to Agpeya",
                        description = "Study notes with audio recording",
                        levelId = 1L,
                        levelName = "Level 1",
                        topicId = 1L,
                        topicName = "Hymns",
                        lessonId = null,
                        lessonName = null,
                        linkedExamId = null,
                        linkedExamTitle = null,
                        pinnedByAdmin = true,
                        publishedAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                        studied = false,
                        bookmarked = true,
                        openCount = 2,
                        attachments = listOf(
                            MaterialAttachment(
                                id = 1L,
                                materialId = 1L,
                                attachmentType = MaterialAttachmentType.PDF,
                                title = "Agpeya.pdf",
                                displayOrder = 0,
                                fileUrl = "https://example.com/a.pdf",
                                externalUrl = null,
                                linkProvider = null,
                                originalFileName = "Agpeya.pdf",
                                mimeType = "application/pdf",
                                fileSizeBytes = 1024L,
                                durationSeconds = null,
                                createdAt = LocalDateTime(LocalDate(2026, 1, 1), LocalTime(10, 0)),
                                localOfflinePath = "/local/a.pdf"
                            )
                        )
                    )
                )
            ),
            listener = object : MyMaterialsInteractionListener {
                override fun onSearchQueryChange(query: String) = Unit
                override fun onSelectAllFilter() = Unit
                override fun onToggleBookmarkedOnly() = Unit
                override fun onToggleUnstudiedOnly() = Unit
                override fun onToggleOfflineOnly() = Unit
                override fun onClickLevelFilter() = Unit
                override fun onSelectLevel(level: LookupResponse) = Unit
                override fun onDismissLevelSheet() = Unit
                override fun onClickTopicFilter() = Unit
                override fun onSelectTopic(topic: QuestionTopic?) = Unit
                override fun onDismissTopicSheet() = Unit
                override fun onClickLessonFilter() = Unit
                override fun onSelectLesson(lesson: QuestionTopicLesson?) = Unit
                override fun onDismissLessonSheet() = Unit
                override fun onClickTypeFilter() = Unit
                override fun onSelectType(type: MaterialAttachmentType?) = Unit
                override fun onDismissTypeSheet() = Unit
                override fun onClickMaterial(material: StudentMaterialSummary) = Unit
                override fun onToggleStudied(material: StudentMaterialSummary) = Unit
                override fun onToggleBookmark(material: StudentMaterialSummary) = Unit
                override fun onReload() = Unit
                override fun onLoadMore() = Unit
            }
        )
    }
}
