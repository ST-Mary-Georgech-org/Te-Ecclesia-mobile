package com.teEcclesia.exams.presentation.screen.adminExamInsights

import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AdminSubmissionSummary
import com.teEcclesia.exams.domain.model.ExamInsights
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.GradebookSortOption
import com.teEcclesia.exams.domain.model.GradebookStudent
import com.teEcclesia.exams.domain.model.GradebookStudentStatus
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.domain.validation.DirectGradeValidationError
import com.teEcclesia.exams.domain.validation.DirectGradeValidator
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_direct_grade_duplicate_code
import teecclesia.designsystem.generated.resources.error_direct_grade_invalid_format
import teecclesia.designsystem.generated.resources.error_direct_grade_out_of_range
import teecclesia.designsystem.generated.resources.error_direct_grade_score_required
import teecclesia.designsystem.generated.resources.exam_insights_tab
import teecclesia.designsystem.generated.resources.gradebook_sort_name_asc
import teecclesia.designsystem.generated.resources.gradebook_sort_score_asc
import teecclesia.designsystem.generated.resources.gradebook_sort_score_desc
import teecclesia.designsystem.generated.resources.gradebook_sort_status
import teecclesia.designsystem.generated.resources.gradebook_status_absent
import teecclesia.designsystem.generated.resources.gradebook_status_direct_graded
import teecclesia.designsystem.generated.resources.gradebook_status_graded
import teecclesia.designsystem.generated.resources.gradebook_status_in_progress
import teecclesia.designsystem.generated.resources.gradebook_status_not_submitted
import teecclesia.designsystem.generated.resources.gradebook_status_pending_review
import teecclesia.designsystem.generated.resources.gradebook_tab
import teecclesia.designsystem.generated.resources.submissions_title
import teecclesia.designsystem.generated.resources.visibility_questions_and_feedback
import teecclesia.designsystem.generated.resources.visibility_score_only

data class AdminExamInsightsUiState(
    val examId: Long = 0L,
    val examTitle: String = "",
    val examType: ExamType = ExamType.ONLINE,
    val selectedTab: AdminExamInsightsTab = AdminExamInsightsTab.INSIGHTS,
    val isLoadingInsights: Boolean = true,
    val isInsightsError: Boolean = false,
    val isRefreshing: Boolean = false,
    val insights: ExamInsights? = null,
    val isExportingExcel: Boolean = false,
    val gradebookStudents: List<GradebookStudent> = emptyList(),
    val isLoadingGradebook: Boolean = false,
    val isLoadingMoreGradebook: Boolean = false,
    val isGradebookError: Boolean = false,
    val searchQuery: String = "",
    val selectedStatusFilter: GradebookStudentStatus? = null,
    val availableYears: List<LookupResponse> = emptyList(),
    val selectedYearFilter: LookupResponse? = null,
    val isYearFilterSheetVisible: Boolean = false,
    val selectedSort: GradebookSortOption = GradebookSortOption.NAME_ASC,
    val isSortSheetVisible: Boolean = false,
    val pendingDirectGrades: Map<String, PendingDirectGradeEdit> = emptyMap(),
    val editingStudent: GradebookStudent? = null,
    val editScoreText: String = "",
    val editAbsent: Boolean = false,
    val editNotes: String = "",
    val isSavingDirectGrades: Boolean = false,
    val isDeletingDirectGrade: Boolean = false,
    val isPublishSheetVisible: Boolean = false,
    val publishVisibilityMode: ResultVisibilityMode = ResultVisibilityMode.SCORE_ONLY,
    val publishShowCorrectAnswers: Boolean = false,
    val publishNotifyStudents: Boolean = true,
    val isPublishingResults: Boolean = false,
    val isUnpublishConfirmVisible: Boolean = false,
    val submissions: List<AdminSubmissionSummary> = emptyList(),
    val submissionsTotalCount: Long = 0L,
    val submissionsPendingReviewCount: Long = 0L,
    val submissionsArchivedCount: Long = 0L,
    val selectedSubmissionFilter: AdminSubmissionFilterStatus = AdminSubmissionFilterStatus.ALL,
    val isLoadingSubmissions: Boolean = false,
    val isLoadingMoreSubmissions: Boolean = false,
    val isSubmissionsError: Boolean = false
)

fun AdminExamInsightsUiState.availableTabs(): List<AdminExamInsightsTab> {
    return if (examType == ExamType.ONLINE) {
        listOf(
            AdminExamInsightsTab.INSIGHTS,
            AdminExamInsightsTab.GRADEBOOK,
            AdminExamInsightsTab.SUBMISSIONS
        )
    } else {
        listOf(
            AdminExamInsightsTab.INSIGHTS,
            AdminExamInsightsTab.GRADEBOOK
        )
    }
}

fun AdminExamInsightsUiState.maxScore(): Double {
    return insights?.totalScore ?: gradebookStudents.firstOrNull()?.maxScore ?: 100.0
}

fun AdminExamInsightsUiState.editScoreValidationError(): DirectGradeValidationError? {
    return DirectGradeValidator.validateScoreInput(
        scoreInput = editScoreText,
        absent = editAbsent,
        maxScore = maxScore()
    )
}

fun AdminExamInsightsUiState.isQuickSaveEnabled(): Boolean {
    return !isSavingDirectGrades && !isDeletingDirectGrade && editScoreValidationError() == null
}

fun AdminExamInsightsUiState.hasInvalidPendingBatchGrades(): Boolean {
    return pendingDirectGrades.values.any { it.validationError != null }
}

fun AdminExamInsightsTab.toLabelResource(): StringResource {
    return when (this) {
        AdminExamInsightsTab.INSIGHTS -> Res.string.exam_insights_tab
        AdminExamInsightsTab.GRADEBOOK -> Res.string.gradebook_tab
        AdminExamInsightsTab.SUBMISSIONS -> Res.string.submissions_title
    }
}

fun GradebookStudentStatus.toLabelResource(): StringResource {
    return when (this) {
        GradebookStudentStatus.GRADED -> Res.string.gradebook_status_graded
        GradebookStudentStatus.PENDING_MANUAL_REVIEW -> Res.string.gradebook_status_pending_review
        GradebookStudentStatus.DIRECT_GRADED -> Res.string.gradebook_status_direct_graded
        GradebookStudentStatus.ABSENT -> Res.string.gradebook_status_absent
        GradebookStudentStatus.NOT_SUBMITTED -> Res.string.gradebook_status_not_submitted
        GradebookStudentStatus.IN_PROGRESS -> Res.string.gradebook_status_in_progress
    }
}

fun GradebookSortOption.toLabelResource(): StringResource {
    return when (this) {
        GradebookSortOption.NAME_ASC -> Res.string.gradebook_sort_name_asc
        GradebookSortOption.SCORE_DESC -> Res.string.gradebook_sort_score_desc
        GradebookSortOption.SCORE_ASC -> Res.string.gradebook_sort_score_asc
        GradebookSortOption.STATUS -> Res.string.gradebook_sort_status
    }
}

fun ResultVisibilityMode.toLabelResource(): StringResource {
    return when (this) {
        ResultVisibilityMode.SCORE_ONLY -> Res.string.visibility_score_only
        ResultVisibilityMode.QUESTIONS_AND_FEEDBACK -> Res.string.visibility_questions_and_feedback
    }
}

fun DirectGradeValidationError.toStringResource(): StringResource {
    return when (this) {
        DirectGradeValidationError.SCORE_REQUIRED -> Res.string.error_direct_grade_score_required
        DirectGradeValidationError.INVALID_SCORE_FORMAT -> Res.string.error_direct_grade_invalid_format
        DirectGradeValidationError.SCORE_OUT_OF_RANGE -> Res.string.error_direct_grade_out_of_range
        DirectGradeValidationError.DUPLICATE_STUDENT_CODE -> Res.string.error_direct_grade_duplicate_code
    }
}
