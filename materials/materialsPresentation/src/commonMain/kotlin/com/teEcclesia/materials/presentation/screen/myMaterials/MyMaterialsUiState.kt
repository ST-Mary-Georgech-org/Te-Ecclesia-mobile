package com.teEcclesia.materials.presentation.screen.myMaterials

import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.StudentMaterialProgress
import com.teEcclesia.materials.domain.model.StudentMaterialSummary

data class MyMaterialsUiState(
    val materials: List<StudentMaterialSummary> = emptyList(),
    val progress: StudentMaterialProgress? = null,
    val availableLevels: List<LookupResponse> = emptyList(),
    val selectedLevel: LookupResponse? = null,
    val topics: List<QuestionTopic> = emptyList(),
    val selectedTopic: QuestionTopic? = null,
    val selectedLesson: QuestionTopicLesson? = null,
    val selectedAttachmentType: MaterialAttachmentType? = null,
    val bookmarkedOnly: Boolean = false,
    val unstudiedOnly: Boolean = false,
    val offlineOnly: Boolean = false,
    val searchQuery: String = "",
    val isOfflineMode: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false,
    val isLevelSheetVisible: Boolean = false,
    val isTopicSheetVisible: Boolean = false,
    val isLessonSheetVisible: Boolean = false,
    val isTypeSheetVisible: Boolean = false,
    val togglingStudiedIds: Set<Long> = emptySet(),
    val togglingBookmarkIds: Set<Long> = emptySet()
)

fun MyMaterialsUiState.hasActiveFilters(): Boolean =
    bookmarkedOnly || unstudiedOnly || offlineOnly ||
        selectedTopic != null || selectedLesson != null ||
        selectedAttachmentType != null || searchQuery.isNotBlank()
