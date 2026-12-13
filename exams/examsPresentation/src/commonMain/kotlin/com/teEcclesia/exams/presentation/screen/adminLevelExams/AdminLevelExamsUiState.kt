package com.teEcclesia.exams.presentation.screen.adminLevelExams

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminExamStatus
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.model.QuestionType
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.status_active
import teecclesia.designsystem.generated.resources.status_ended
import teecclesia.designsystem.generated.resources.status_upcoming

data class AdminLevelExamsUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val availableTabs: List<AdminLevelTab> = listOf(AdminLevelTab.EXAMS, AdminLevelTab.QUESTION_BANK),
    val selectedTab: AdminLevelTab = AdminLevelTab.EXAMS,
    val exams: List<AdminExamSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false,
    val topics: List<QuestionTopic> = emptyList(),
    val isLoadingTopics: Boolean = false,
    val bankQuestions: List<AdminBankQuestionSummary> = emptyList(),
    val isLoadingBank: Boolean = false,
    val isRefreshingBank: Boolean = false,
    val isLoadingMoreBank: Boolean = false,
    val isBankError: Boolean = false,
    val hasLoadedBankOnce: Boolean = false,
    val searchQuery: String = "",
    val selectedTopicFilter: QuestionTopic? = null,
    val selectedLessonFilter: QuestionTopicLesson? = null,
    val selectedTypeFilter: QuestionType? = null,
    val selectedDifficultyFilter: QuestionDifficulty? = null,
    val isTopicFilterSheetVisible: Boolean = false,
    val isLessonFilterSheetVisible: Boolean = false,
    val isTypeFilterSheetVisible: Boolean = false,
    val isDifficultyFilterSheetVisible: Boolean = false,
    val questionPendingDelete: AdminBankQuestionSummary? = null,
    val isExportingLevelExcel: Boolean = false
)

fun AdminExamStatus.toLabelResource(): StringResource {
    return when (this) {
        AdminExamStatus.UPCOMING -> Res.string.status_upcoming
        AdminExamStatus.ACTIVE -> Res.string.status_active
        AdminExamStatus.ENDED -> Res.string.status_ended
    }
}

fun AdminExamStatus.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        AdminExamStatus.ACTIVE -> colorScheme.primary
        AdminExamStatus.UPCOMING -> colorScheme.tertiary
        AdminExamStatus.ENDED -> colorScheme.outline
    }
}
