package com.teEcclesia.exams.presentation.screen.myExams

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.exams.domain.model.StudentExamSummary
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.status_active
import teecclesia.designsystem.generated.resources.status_missed
import teecclesia.designsystem.generated.resources.status_submitted
import teecclesia.designsystem.generated.resources.status_upcoming

data class MyExamsUiState(
    val exams: List<StudentExamSummary> = emptyList(),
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
    }
}

fun StudentExamStatus.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        StudentExamStatus.ACTIVE -> colorScheme.primary
        StudentExamStatus.UPCOMING -> colorScheme.tertiary
        StudentExamStatus.SUBMITTED -> colorScheme.secondary
        StudentExamStatus.MISSED -> colorScheme.error
    }
}

