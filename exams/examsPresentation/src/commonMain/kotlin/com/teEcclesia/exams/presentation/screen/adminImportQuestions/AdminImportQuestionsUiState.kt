package com.teEcclesia.exams.presentation.screen.adminImportQuestions

import com.teEcclesia.exams.domain.model.NewLessonPreview
import com.teEcclesia.exams.domain.model.ParsedImportQuestionItem
import com.teEcclesia.exams.domain.model.QuestionImportPreview
import com.teEcclesia.exams.domain.validation.ExcelFileValidationError
import com.teEcclesia.exams.domain.validation.ImportQuestionValidationError
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_excel_empty_file
import teecclesia.designsystem.generated.resources.error_excel_empty_name
import teecclesia.designsystem.generated.resources.error_excel_invalid_extension
import teecclesia.designsystem.generated.resources.error_excel_too_large
import teecclesia.designsystem.generated.resources.error_import_q_audio_duration_positive
import teecclesia.designsystem.generated.resources.error_import_q_difficulty_required
import teecclesia.designsystem.generated.resources.error_import_q_fill_blank_mismatch
import teecclesia.designsystem.generated.resources.error_import_q_fill_blank_missing_placeholder
import teecclesia.designsystem.generated.resources.error_import_q_matching_incomplete_pair
import teecclesia.designsystem.generated.resources.error_import_q_matching_min_pairs
import teecclesia.designsystem.generated.resources.error_import_q_mcq_min_options
import teecclesia.designsystem.generated.resources.error_import_q_mcq_multi_one_correct
import teecclesia.designsystem.generated.resources.error_import_q_mcq_single_one_correct
import teecclesia.designsystem.generated.resources.error_import_q_ordering_min_items
import teecclesia.designsystem.generated.resources.error_import_q_points_positive
import teecclesia.designsystem.generated.resources.error_import_q_short_answer_needs_accepted
import teecclesia.designsystem.generated.resources.error_import_q_text_required
import teecclesia.designsystem.generated.resources.error_import_q_tf_needs_boolean
import teecclesia.designsystem.generated.resources.error_import_q_type_required

data class AdminImportQuestionsUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val selectedFileName: String? = null,
    val fileValidationError: ExcelFileValidationError? = null,
    val isDownloadingTemplate: Boolean = false,
    val isUploadingPreview: Boolean = false,
    val isConfirmingImport: Boolean = false,
    val preview: QuestionImportPreview? = null,
    val items: List<ParsedImportQuestionItem> = emptyList(),
    val selectedFilter: ImportQuestionFilter = ImportQuestionFilter.ALL,
    val isNewTopicsExpanded: Boolean = false,
    val editingDraft: EditImportQuestionDraft? = null
) {
    val validCount: Int
        get() = items.count { it.valid }

    val invalidCount: Int
        get() = items.count { !it.valid }

    val newTopicsToCreate: List<String>
        get() = preview?.newTopicsToCreate.orEmpty()

    val newLessonsToCreate: List<NewLessonPreview>
        get() = preview?.newLessonsToCreate.orEmpty()

    val filteredItems: List<ParsedImportQuestionItem>
        get() = when (selectedFilter) {
            ImportQuestionFilter.ALL -> items
            ImportQuestionFilter.VALID -> items.filter { it.valid }
            ImportQuestionFilter.INVALID -> items.filter { !it.valid }
        }

    val canConfirm: Boolean
        get() = items.isNotEmpty() && invalidCount == 0 && !isConfirmingImport && !isUploadingPreview
}

fun ExcelFileValidationError.toStringResource(): StringResource {
    return when (this) {
        ExcelFileValidationError.EMPTY_FILE_NAME -> Res.string.error_excel_empty_name
        ExcelFileValidationError.INVALID_EXTENSION -> Res.string.error_excel_invalid_extension
        ExcelFileValidationError.EMPTY_FILE -> Res.string.error_excel_empty_file
        ExcelFileValidationError.FILE_TOO_LARGE -> Res.string.error_excel_too_large
    }
}

fun ImportQuestionValidationError.toStringResource(): StringResource {
    return when (this) {
        ImportQuestionValidationError.QUESTION_TYPE_REQUIRED -> Res.string.error_import_q_type_required
        ImportQuestionValidationError.DIFFICULTY_REQUIRED -> Res.string.error_import_q_difficulty_required
        ImportQuestionValidationError.QUESTION_TEXT_REQUIRED -> Res.string.error_import_q_text_required
        ImportQuestionValidationError.BASE_POINTS_MUST_BE_POSITIVE -> Res.string.error_import_q_points_positive
        ImportQuestionValidationError.MCQ_MIN_OPTIONS -> Res.string.error_import_q_mcq_min_options
        ImportQuestionValidationError.MCQ_SINGLE_EXACTLY_ONE_CORRECT -> Res.string.error_import_q_mcq_single_one_correct
        ImportQuestionValidationError.MCQ_MULTI_MIN_ONE_CORRECT -> Res.string.error_import_q_mcq_multi_one_correct
        ImportQuestionValidationError.TRUE_FALSE_NEEDS_CORRECT_BOOLEAN -> Res.string.error_import_q_tf_needs_boolean
        ImportQuestionValidationError.MATCHING_MIN_PAIRS -> Res.string.error_import_q_matching_min_pairs
        ImportQuestionValidationError.MATCHING_INCOMPLETE_PAIR -> Res.string.error_import_q_matching_incomplete_pair
        ImportQuestionValidationError.ORDERING_MIN_ITEMS -> Res.string.error_import_q_ordering_min_items
        ImportQuestionValidationError.FILL_IN_BLANK_MISSING_PLACEHOLDER -> Res.string.error_import_q_fill_blank_missing_placeholder
        ImportQuestionValidationError.FILL_IN_BLANK_MISMATCH -> Res.string.error_import_q_fill_blank_mismatch
        ImportQuestionValidationError.SHORT_ANSWER_NEEDS_ACCEPTED -> Res.string.error_import_q_short_answer_needs_accepted
        ImportQuestionValidationError.AUDIO_DURATION_MUST_BE_POSITIVE -> Res.string.error_import_q_audio_duration_positive
    }
}
