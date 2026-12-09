package com.teEcclesia.exams.presentation.shared.mapper

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.teEcclesia.exams.domain.model.AdminSubmissionFilterStatus
import com.teEcclesia.exams.domain.model.AnswerGradingStatus
import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.GradingActionType
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.SubmissionGradingStatus
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.badge_auto_graded
import teecclesia.designsystem.generated.resources.badge_manual_graded
import teecclesia.designsystem.generated.resources.badge_optional_auto
import teecclesia.designsystem.generated.resources.difficulty_easy
import teecclesia.designsystem.generated.resources.difficulty_hard
import teecclesia.designsystem.generated.resources.difficulty_medium
import teecclesia.designsystem.generated.resources.filter_all
import teecclesia.designsystem.generated.resources.filter_graded
import teecclesia.designsystem.generated.resources.filter_pending_review
import teecclesia.designsystem.generated.resources.grading_action_archived
import teecclesia.designsystem.generated.resources.grading_action_auto_graded
import teecclesia.designsystem.generated.resources.grading_action_direct_grade_recorded
import teecclesia.designsystem.generated.resources.grading_action_direct_grade_updated
import teecclesia.designsystem.generated.resources.grading_action_manual_grade
import teecclesia.designsystem.generated.resources.grading_action_marked_absent
import teecclesia.designsystem.generated.resources.grading_action_max_score_rescaled
import teecclesia.designsystem.generated.resources.grading_action_unarchived
import teecclesia.designsystem.generated.resources.lesson_number_only
import teecclesia.designsystem.generated.resources.lesson_number_with_title
import teecclesia.designsystem.generated.resources.qtype_audio_recording
import teecclesia.designsystem.generated.resources.qtype_audio_recording_desc
import teecclesia.designsystem.generated.resources.qtype_essay
import teecclesia.designsystem.generated.resources.qtype_essay_desc
import teecclesia.designsystem.generated.resources.qtype_file_upload
import teecclesia.designsystem.generated.resources.qtype_file_upload_desc
import teecclesia.designsystem.generated.resources.qtype_fill_blank
import teecclesia.designsystem.generated.resources.qtype_fill_blank_desc
import teecclesia.designsystem.generated.resources.qtype_matching
import teecclesia.designsystem.generated.resources.qtype_matching_desc
import teecclesia.designsystem.generated.resources.qtype_mcq_multi
import teecclesia.designsystem.generated.resources.qtype_mcq_multi_desc
import teecclesia.designsystem.generated.resources.qtype_mcq_single
import teecclesia.designsystem.generated.resources.qtype_mcq_single_desc
import teecclesia.designsystem.generated.resources.qtype_ordering
import teecclesia.designsystem.generated.resources.qtype_ordering_desc
import teecclesia.designsystem.generated.resources.qtype_short_answer
import teecclesia.designsystem.generated.resources.qtype_short_answer_desc
import teecclesia.designsystem.generated.resources.qtype_true_false
import teecclesia.designsystem.generated.resources.qtype_true_false_desc
import teecclesia.designsystem.generated.resources.status_auto_graded
import teecclesia.designsystem.generated.resources.status_fully_graded
import teecclesia.designsystem.generated.resources.status_manually_graded
import teecclesia.designsystem.generated.resources.status_pending_manual_review
import teecclesia.designsystem.generated.resources.submission_filter_archived
import teecclesia.designsystem.generated.resources.submission_reason_badge_app_kill
import teecclesia.designsystem.generated.resources.submission_reason_badge_back_exit
import teecclesia.designsystem.generated.resources.submission_reason_badge_backgrounding
import teecclesia.designsystem.generated.resources.submission_reason_badge_time_expired
import teecclesia.designsystem.generated.resources.submission_reason_repeated_app_kill
import teecclesia.designsystem.generated.resources.submission_reason_repeated_backgrounding
import teecclesia.designsystem.generated.resources.submission_reason_time_expired
import teecclesia.designsystem.generated.resources.submission_reason_user_back_exit
import kotlin.math.abs
import kotlin.math.roundToInt

private val BLANK_PLACEHOLDER_REGEX = Regex("""\{\{(\d+)\}\}""")
private const val SECONDS_PER_MINUTE = 60

fun Double.formatScore(): String {
    val scaled = (this * 100.0).roundToInt()
    val whole = scaled / 100
    val rem = abs(scaled % 100)
    return when {
        rem == 0 -> whole.toString()
        rem % 10 == 0 -> "$whole.${rem / 10}"
        else -> "$whole.${rem.toString().padStart(2, '0')}"
    }
}

fun Int.formatDuration(): String {
    val safe = coerceAtLeast(0)
    val mins = (safe / SECONDS_PER_MINUTE).toString().padStart(2, '0')
    val secs = (safe % SECONDS_PER_MINUTE).toString().padStart(2, '0')
    return "$mins:$secs"
}

fun QuestionType.toLabelResource(): StringResource {
    return when (this) {
        QuestionType.MULTIPLE_CHOICE_SINGLE -> Res.string.qtype_mcq_single
        QuestionType.MULTIPLE_CHOICE_MULTI -> Res.string.qtype_mcq_multi
        QuestionType.TRUE_FALSE -> Res.string.qtype_true_false
        QuestionType.MATCHING -> Res.string.qtype_matching
        QuestionType.ORDERING -> Res.string.qtype_ordering
        QuestionType.SHORT_ANSWER -> Res.string.qtype_short_answer
        QuestionType.FILL_IN_THE_BLANK -> Res.string.qtype_fill_blank
        QuestionType.ESSAY -> Res.string.qtype_essay
        QuestionType.FILE_UPLOAD -> Res.string.qtype_file_upload
        QuestionType.AUDIO_RECORDING -> Res.string.qtype_audio_recording
    }
}

fun QuestionType.toDescriptionResource(): StringResource {
    return when (this) {
        QuestionType.MULTIPLE_CHOICE_SINGLE -> Res.string.qtype_mcq_single_desc
        QuestionType.MULTIPLE_CHOICE_MULTI -> Res.string.qtype_mcq_multi_desc
        QuestionType.TRUE_FALSE -> Res.string.qtype_true_false_desc
        QuestionType.MATCHING -> Res.string.qtype_matching_desc
        QuestionType.ORDERING -> Res.string.qtype_ordering_desc
        QuestionType.SHORT_ANSWER -> Res.string.qtype_short_answer_desc
        QuestionType.FILL_IN_THE_BLANK -> Res.string.qtype_fill_blank_desc
        QuestionType.ESSAY -> Res.string.qtype_essay_desc
        QuestionType.FILE_UPLOAD -> Res.string.qtype_file_upload_desc
        QuestionType.AUDIO_RECORDING -> Res.string.qtype_audio_recording_desc
    }
}

fun QuestionType.toGradingBadgeResource(): StringResource {
    return when {
        isAlwaysAutoGraded() -> Res.string.badge_auto_graded
        supportsAutoGradeToggle() -> Res.string.badge_optional_auto
        else -> Res.string.badge_manual_graded
    }
}

fun QuestionType.isAlwaysAutoGraded(): Boolean {
    return when (this) {
        QuestionType.MULTIPLE_CHOICE_SINGLE,
        QuestionType.MULTIPLE_CHOICE_MULTI,
        QuestionType.TRUE_FALSE,
        QuestionType.MATCHING,
        QuestionType.ORDERING -> true

        QuestionType.SHORT_ANSWER,
        QuestionType.FILL_IN_THE_BLANK,
        QuestionType.ESSAY,
        QuestionType.FILE_UPLOAD,
        QuestionType.AUDIO_RECORDING -> false
    }
}

fun QuestionType.supportsAutoGradeToggle(): Boolean {
    return this == QuestionType.SHORT_ANSWER || this == QuestionType.FILL_IN_THE_BLANK
}

fun QuestionType.supportsPartialCredit(): Boolean {
    return when (this) {
        QuestionType.MULTIPLE_CHOICE_MULTI,
        QuestionType.MATCHING,
        QuestionType.ORDERING,
        QuestionType.FILL_IN_THE_BLANK -> true

        QuestionType.MULTIPLE_CHOICE_SINGLE,
        QuestionType.TRUE_FALSE,
        QuestionType.SHORT_ANSWER,
        QuestionType.ESSAY,
        QuestionType.FILE_UPLOAD,
        QuestionType.AUDIO_RECORDING -> false
    }
}

fun QuestionDifficulty.toLabelResource(): StringResource {
    return when (this) {
        QuestionDifficulty.EASY -> Res.string.difficulty_easy
        QuestionDifficulty.MEDIUM -> Res.string.difficulty_medium
        QuestionDifficulty.HARD -> Res.string.difficulty_hard
    }
}

fun QuestionDifficulty.toColor(colorScheme: ColorScheme): Color {
    return when (this) {
        QuestionDifficulty.EASY -> colorScheme.primary
        QuestionDifficulty.MEDIUM -> colorScheme.tertiary
        QuestionDifficulty.HARD -> colorScheme.error
    }
}

fun SubmissionGradingStatus.toLabelResource(): StringResource {
    return when (this) {
        SubmissionGradingStatus.AUTO_GRADED -> Res.string.status_auto_graded
        SubmissionGradingStatus.PENDING_MANUAL_REVIEW -> Res.string.status_pending_manual_review
        SubmissionGradingStatus.FULLY_GRADED -> Res.string.status_fully_graded
    }
}

fun SubmissionGradingStatus.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        SubmissionGradingStatus.AUTO_GRADED -> colorScheme.primary
        SubmissionGradingStatus.PENDING_MANUAL_REVIEW -> colorScheme.tertiary
        SubmissionGradingStatus.FULLY_GRADED -> colorScheme.secondary
    }
}

fun AnswerGradingStatus.toLabelResource(): StringResource {
    return when (this) {
        AnswerGradingStatus.AUTO_GRADED -> Res.string.status_auto_graded
        AnswerGradingStatus.PENDING_MANUAL_REVIEW -> Res.string.status_pending_manual_review
        AnswerGradingStatus.MANUALLY_GRADED -> Res.string.status_manually_graded
    }
}

fun AnswerGradingStatus.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        AnswerGradingStatus.AUTO_GRADED -> colorScheme.primary
        AnswerGradingStatus.PENDING_MANUAL_REVIEW -> colorScheme.tertiary
        AnswerGradingStatus.MANUALLY_GRADED -> colorScheme.secondary
    }
}

fun AdminSubmissionFilterStatus.toLabelResource(): StringResource {
    return when (this) {
        AdminSubmissionFilterStatus.ALL -> Res.string.filter_all
        AdminSubmissionFilterStatus.PENDING_MANUAL_REVIEW -> Res.string.filter_pending_review
        AdminSubmissionFilterStatus.GRADED -> Res.string.filter_graded
        AdminSubmissionFilterStatus.ARCHIVED -> Res.string.submission_filter_archived
    }
}

fun GradingActionType.toLabelResource(): StringResource {
    return when (this) {
        GradingActionType.AUTO_GRADED -> Res.string.grading_action_auto_graded
        GradingActionType.MANUAL_GRADE -> Res.string.grading_action_manual_grade
        GradingActionType.MAX_SCORE_RESCALED -> Res.string.grading_action_max_score_rescaled
        GradingActionType.ARCHIVED -> Res.string.grading_action_archived
        GradingActionType.UNARCHIVED -> Res.string.grading_action_unarchived
        GradingActionType.DIRECT_GRADE_RECORDED -> Res.string.grading_action_direct_grade_recorded
        GradingActionType.DIRECT_GRADE_UPDATED -> Res.string.grading_action_direct_grade_updated
        GradingActionType.MARKED_ABSENT -> Res.string.grading_action_marked_absent
    }
}

fun GradingActionType.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        GradingActionType.AUTO_GRADED -> colorScheme.primary
        GradingActionType.MANUAL_GRADE -> colorScheme.secondary
        GradingActionType.MAX_SCORE_RESCALED -> colorScheme.tertiary
        GradingActionType.ARCHIVED -> colorScheme.error
        GradingActionType.UNARCHIVED -> colorScheme.primary
        GradingActionType.DIRECT_GRADE_RECORDED -> colorScheme.secondary
        GradingActionType.DIRECT_GRADE_UPDATED -> colorScheme.secondary
        GradingActionType.MARKED_ABSENT -> colorScheme.error
    }
}

fun ExamSubmissionReason.toBadgeLabelResource(): StringResource? {
    return when (this) {
        ExamSubmissionReason.NORMAL -> null
        ExamSubmissionReason.USER_BACK_EXIT -> Res.string.submission_reason_badge_back_exit
        ExamSubmissionReason.REPEATED_BACKGROUNDING -> Res.string.submission_reason_badge_backgrounding
        ExamSubmissionReason.REPEATED_APP_KILL -> Res.string.submission_reason_badge_app_kill
        ExamSubmissionReason.TIME_EXPIRED -> Res.string.submission_reason_badge_time_expired
    }
}

fun ExamSubmissionReason.toBannerMessageResource(): StringResource? {
    return when (this) {
        ExamSubmissionReason.NORMAL -> null
        ExamSubmissionReason.USER_BACK_EXIT -> Res.string.submission_reason_user_back_exit
        ExamSubmissionReason.REPEATED_BACKGROUNDING -> Res.string.submission_reason_repeated_backgrounding
        ExamSubmissionReason.REPEATED_APP_KILL -> Res.string.submission_reason_repeated_app_kill
        ExamSubmissionReason.TIME_EXPIRED -> Res.string.submission_reason_time_expired
    }
}

fun ExamSubmissionReason.toBadgeColor(colorScheme: ColorScheme): Color {
    return when (this) {
        ExamSubmissionReason.NORMAL -> colorScheme.primary
        ExamSubmissionReason.USER_BACK_EXIT -> colorScheme.tertiary
        ExamSubmissionReason.REPEATED_BACKGROUNDING -> colorScheme.error
        ExamSubmissionReason.REPEATED_APP_KILL -> colorScheme.error
        ExamSubmissionReason.TIME_EXPIRED -> colorScheme.tertiary
    }
}

fun extractBlankIndices(questionText: String): List<Int> {
    return BLANK_PLACEHOLDER_REGEX.findAll(questionText)
        .mapNotNull { it.groupValues[1].toIntOrNull()?.takeIf { index -> index > 0 } }
        .distinct()
        .sorted()
        .toList()
}

@Composable
fun formatLessonLabel(lessonNumber: Int, title: String?): String {
    val trimmedTitle = title?.trim()?.ifEmpty { null }
    return if (trimmedTitle != null) {
        stringResource(Res.string.lesson_number_with_title, lessonNumber, trimmedTitle)
    } else {
        stringResource(Res.string.lesson_number_only, lessonNumber)
    }
}

fun mimeTypeFromFileName(fileName: String): String {
    return when (fileName.substringAfterLast('.', "").lowercase()) {
        "pdf" -> "application/pdf"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "m4a", "mp4" -> "audio/mp4"
        "aac" -> "audio/aac"
        else -> "image/jpeg"
    }
}
