package com.teEcclesia.exams.presentation.screen.myExams

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.teEcclesia.exams.domain.model.ExamBlockReason
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.StudentExamBlockInfo
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import com.teEcclesia.shared.domain.utils.getNow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.exam_blocked_attendance_message
import teecclesia.designsystem.generated.resources.exam_blocked_manual_message
import teecclesia.designsystem.generated.resources.exam_status_blocked
import teecclesia.designsystem.generated.resources.status_active
import teecclesia.designsystem.generated.resources.status_missed
import teecclesia.designsystem.generated.resources.status_submitted
import teecclesia.designsystem.generated.resources.status_upcoming

data class MyExamsUiState(
    val selectedStudyTab: StudyTab = StudyTab.MATERIALS,
    val showMaterialsTab: Boolean = true,
    val showExamsTab: Boolean = true,
    val exams: List<StudentExamSummary> = emptyList(),
    val pendingDrafts: List<LocalExamDraft> = emptyList(),
    val retryingAttemptIds: Set<String> = emptySet(),
    val showRoleSwitcher: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false
)

fun StudentExamStatus.toLabelResource(): StringResource {
    return when (this) {
        StudentExamStatus.UPCOMING -> Res.string.status_upcoming
        StudentExamStatus.ACTIVE -> Res.string.status_active
        StudentExamStatus.SUBMITTED -> Res.string.status_submitted
        StudentExamStatus.MISSED -> Res.string.status_missed
        StudentExamStatus.BLOCKED -> Res.string.exam_status_blocked
    }
}

fun StudentExamStatus.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        StudentExamStatus.ACTIVE -> colorScheme.primary
        StudentExamStatus.UPCOMING -> colorScheme.tertiary
        StudentExamStatus.SUBMITTED -> colorScheme.secondary
        StudentExamStatus.MISSED -> colorScheme.error
        StudentExamStatus.BLOCKED -> colorScheme.error
    }
}

@Composable
fun StudentExamBlockInfo?.toBlockReasonText(): String {
    if (this == null || reason == ExamBlockReason.MANUAL) {
        return stringResource(Res.string.exam_blocked_manual_message)
    }
    return stringResource(
        Res.string.exam_blocked_attendance_message,
        attendedEventsCount ?: 0,
        requiredEventsCount ?: 0,
        actualAttendancePercentage ?: 0,
        requiredAttendancePercentage ?: 0
    )
}

fun StudentExamSummary.isResumableOrActive(): Boolean {
    if (status == StudentExamStatus.ACTIVE) return true
    val effectiveEnd = attemptEffectiveEndAt ?: return false
    return status != StudentExamStatus.SUBMITTED &&
        status != StudentExamStatus.BLOCKED &&
        getNow() <= effectiveEnd
}

