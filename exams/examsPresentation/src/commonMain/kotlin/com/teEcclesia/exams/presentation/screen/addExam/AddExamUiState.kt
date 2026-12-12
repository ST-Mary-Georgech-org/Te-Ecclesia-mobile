package com.teEcclesia.exams.presentation.screen.addExam

import com.teEcclesia.exams.domain.model.AdminBankQuestionSummary
import com.teEcclesia.exams.domain.model.AdminBlockedUser
import com.teEcclesia.exams.domain.model.AdminExamAttendanceEvent
import com.teEcclesia.exams.domain.model.BankInventoryItem
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.QuestionDifficulty
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.validation.ExamFormValidationError
import com.teEcclesia.exams.domain.validation.ExamFormValidator
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.lookups.domain.model.LookupResponse
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.end_time_must_be_after_start_time
import teecclesia.designsystem.generated.resources.end_time_must_not_be_before_start_time
import teecclesia.designsystem.generated.resources.error_exam_attendance_events_required
import teecclesia.designsystem.generated.resources.error_exam_attendance_percentage_invalid
import teecclesia.designsystem.generated.resources.error_exam_attendance_percentage_required
import teecclesia.designsystem.generated.resources.error_exam_end_required
import teecclesia.designsystem.generated.resources.error_exam_rules_invalid
import teecclesia.designsystem.generated.resources.error_exam_score_invalid
import teecclesia.designsystem.generated.resources.error_exam_start_required
import teecclesia.designsystem.generated.resources.error_exam_structure_required
import teecclesia.designsystem.generated.resources.error_exam_title_required
import teecclesia.designsystem.generated.resources.error_exam_years_required
import teecclesia.designsystem.generated.resources.error_passing_score_invalid_format
import teecclesia.designsystem.generated.resources.error_passing_score_out_of_range
import teecclesia.designsystem.generated.resources.exam_duration_minutes_invalid
import teecclesia.designsystem.generated.resources.exam_resource_url_invalid
import teecclesia.designsystem.generated.resources.exam_type_direct_grade
import teecclesia.designsystem.generated.resources.exam_type_online

private data class InventoryBucketKey(
    val topicId: Long?,
    val lessonId: Long?,
    val questionType: QuestionType,
    val difficulty: QuestionDifficulty
)

private data class RuleKey(
    val topicId: Long?,
    val lessonIds: Set<Long>,
    val questionType: QuestionType?,
    val difficulty: QuestionDifficulty?
)

data class AddExamUiState(
    val levelId: Long = 0L,
    val levelName: String = "",
    val examId: Long? = null,
    val isLoadingExam: Boolean = examId != null,
    val isLoadError: Boolean = false,
    val showValidationErrors: Boolean = false,
    val pendingTargetYearIds: List<Long> = emptyList(),
    val title: String = "",
    val description: String = "",
    val examType: ExamType = ExamType.ONLINE,
    val selectedYears: List<LookupResponse> = emptyList(),
    val availableYears: List<LookupResponse> = emptyList(),
    val isYearsSheetVisible: Boolean = false,
    val isLoadingYears: Boolean = false,
    val isLoadingMoreYears: Boolean = false,
    val isYearsLoadError: Boolean = false,
    val startDate: LocalDate? = null,
    val startTime: LocalTime? = null,
    val endDate: LocalDate? = null,
    val endTime: LocalTime? = null,
    val durationMinutesText: String = "",
    val resourceUrlText: String = "",
    val resourceLabelText: String = "",
    val isStartDatePickerVisible: Boolean = false,
    val isStartTimePickerVisible: Boolean = false,
    val isEndDatePickerVisible: Boolean = false,
    val isEndTimePickerVisible: Boolean = false,
    val topics: List<QuestionTopic> = emptyList(),
    val defaultTopic: QuestionTopic? = null,
    val isDefaultTopicSheetVisible: Boolean = false,
    val bankInventory: List<BankInventoryItem> = emptyList(),
    val isLoadingInventory: Boolean = true,
    val totalScoreText: String = "20",
    val passingScoreText: String = "",
    val shuffleQuestions: Boolean = true,
    val showQuestionPoints: Boolean = false,
    val structureItems: List<ExamStructureItem> = emptyList(),
    val editingRuleLocalId: Int? = null,
    val isRuleTopicSheetVisible: Boolean = false,
    val isRuleLessonsSheetVisible: Boolean = false,
    val isRuleTypeSheetVisible: Boolean = false,
    val isRuleDifficultySheetVisible: Boolean = false,
    val isPinSheetVisible: Boolean = false,
    val pinSearchQuery: String = "",
    val pinTopicFilter: QuestionTopic? = null,
    val pinBankQuestions: List<AdminBankQuestionSummary> = emptyList(),
    val isLoadingPinBank: Boolean = false,
    val isLoadingMorePinBank: Boolean = false,
    val isPinBankError: Boolean = false,
    val blockedUsers: List<AdminBlockedUser> = emptyList(),
    val isBlockedUsersSheetVisible: Boolean = false,
    val blockedUserSearchQuery: String = "",
    val filterBlockedUsersByLevel: Boolean = true,
    val availableBlockedUsers: List<AdminBlockedUser> = emptyList(),
    val isLoadingBlockedUsers: Boolean = false,
    val isLoadingMoreBlockedUsers: Boolean = false,
    val isBlockedUsersError: Boolean = false,
    val minAttendancePercentageText: String = "",
    val selectedAttendanceEvents: List<AdminExamAttendanceEvent> = emptyList(),
    val isAttendanceEventsSheetVisible: Boolean = false,
    val eventSearchQuery: String = "",
    val availableServices: List<ChurchService> = emptyList(),
    val selectedServiceFilter: ChurchService? = null,
    val isServiceFilterDropdownExpanded: Boolean = false,
    val eventFromDateFilter: LocalDate? = null,
    val eventToDateFilter: LocalDate? = null,
    val isEventFromDatePickerVisible: Boolean = false,
    val isEventToDatePickerVisible: Boolean = false,
    val availableAttendanceEvents: List<ServiceEventSearchItem> = emptyList(),
    val isLoadingAttendanceEvents: Boolean = false,
    val isLoadingMoreAttendanceEvents: Boolean = false,
    val isAttendanceEventsError: Boolean = false,
    val isSaving: Boolean = false
)

fun AddExamUiState.parsedMinAttendancePercentage(): Int? {
    val trimmed = minAttendancePercentageText.trim()
    if (trimmed.isEmpty()) return null
    return trimmed.toIntOrNull()
}

fun AddExamUiState.attendanceBlockingValidationError(): StringResource? {
    val trimmed = minAttendancePercentageText.trim()
    if (trimmed.isNotEmpty()) {
        val parsed = trimmed.toIntOrNull()
        if (parsed == null || parsed !in 1..100) {
            return Res.string.error_exam_attendance_percentage_invalid
        }
        if (selectedAttendanceEvents.isEmpty()) {
            return Res.string.error_exam_attendance_events_required
        }
    } else if (selectedAttendanceEvents.isNotEmpty()) {
        return Res.string.error_exam_attendance_percentage_required
    }
    return null
}

fun AddExamUiState.parsedTotalScore(): Double? {
    return totalScoreText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }
}

fun AddExamUiState.parsedPassingScore(): Double? {
    val trimmed = passingScoreText.trim()
    if (trimmed.isEmpty()) return null
    val total = parsedTotalScore() ?: return null
    if (ExamFormValidator.validatePassingScore(trimmed, total) != null) return null
    return trimmed.toDoubleOrNull()
}

fun AddExamUiState.passingScoreValidationError(): StringResource? {
    val total = parsedTotalScore() ?: return null
    return when (ExamFormValidator.validatePassingScore(passingScoreText, total)) {
        ExamFormValidationError.INVALID_PASSING_SCORE_FORMAT -> {
            Res.string.error_passing_score_invalid_format
        }

        ExamFormValidationError.PASSING_SCORE_OUT_OF_RANGE -> {
            Res.string.error_passing_score_out_of_range
        }

        else -> null
    }
}

fun AddExamUiState.parsedDurationMinutes(): Int? {
    if (examType != ExamType.ONLINE) return null
    val trimmed = durationMinutesText.trim()
    if (trimmed.isEmpty()) return null
    if (ExamFormValidator.validateDurationMinutes(trimmed) != null) return null
    return trimmed.toIntOrNull()
}

fun AddExamUiState.durationMinutesValidationError(): StringResource? {
    if (examType != ExamType.ONLINE) return null
    return when (ExamFormValidator.validateDurationMinutes(durationMinutesText)) {
        ExamFormValidationError.INVALID_DURATION_MINUTES -> Res.string.exam_duration_minutes_invalid
        else -> null
    }
}

fun AddExamUiState.resourceUrlValidationError(): StringResource? {
    if (examType != ExamType.ONLINE) return null
    return when (ExamFormValidator.validateResourceUrl(resourceUrlText)) {
        ExamFormValidationError.INVALID_RESOURCE_URL -> Res.string.exam_resource_url_invalid
        else -> null
    }
}

fun ExamType.toLabelResource(): StringResource {
    return when (this) {
        ExamType.ONLINE -> Res.string.exam_type_online
        ExamType.DIRECT_GRADE -> Res.string.exam_type_direct_grade
    }
}

fun AddExamUiState.totalRandomQuestions(): Int {
    return structureItems.filterIsInstance<BlueprintRuleItem>().sumOf { it.questionCount }
}

fun AddExamUiState.totalPinnedQuestions(): Int {
    return structureItems.count { it is PinnedQuestionItem }
}

fun AddExamUiState.totalQuestions(): Int {
    return totalRandomQuestions() + totalPinnedQuestions()
}

fun AddExamUiState.hasAudioQuestions(): Boolean {
    return structureItems.any { item ->
        when (item) {
            is BlueprintRuleItem -> {
                val selectedLessonIds = item.selectedLessons.map { it.id }.toSet()
                item.questionType == QuestionType.AUDIO_RECORDING ||
                    (item.questionType == null && bankInventory.any { bucket ->
                        bucket.questionType == QuestionType.AUDIO_RECORDING &&
                            bucket.count > 0 &&
                            (item.topic == null || bucket.topicId == item.topic.id) &&
                            (selectedLessonIds.isEmpty() || bucket.lessonId in selectedLessonIds) &&
                            (item.difficulty == null || bucket.difficulty == item.difficulty)
                    })
            }

            is PinnedQuestionItem -> item.question.questionType == QuestionType.AUDIO_RECORDING
        }
    }
}

fun AddExamUiState.computeRuleValidations(): Map<Int, RuleValidationStatus> {
    val remainingByBucket = mutableMapOf<InventoryBucketKey, Int>()
    bankInventory.forEach { item ->
        val key = InventoryBucketKey(item.topicId, item.lessonId, item.questionType, item.difficulty)
        remainingByBucket[key] = (remainingByBucket[key] ?: 0) + item.count
    }

    structureItems.filterIsInstance<PinnedQuestionItem>().forEach { pinned ->
        val q = pinned.question
        val key = InventoryBucketKey(q.topicId, q.lessonId, q.questionType, q.difficulty)
        val currentCount = remainingByBucket[key] ?: 0
        remainingByBucket[key] = (currentCount - 1).coerceAtLeast(0)
    }

    val rules = structureItems.filterIsInstance<BlueprintRuleItem>()
    val ruleOccurrences = rules
        .groupingBy {
            RuleKey(
                topicId = it.topic?.id,
                lessonIds = it.selectedLessons.map { lesson -> lesson.id }.toSet(),
                questionType = it.questionType,
                difficulty = it.difficulty
            )
        }
        .eachCount()

    val orderedRules = rules.sortedByDescending { rule ->
        (if (rule.topic != null) 1 else 0) +
            (if (rule.selectedLessons.isNotEmpty()) 1 else 0) +
            (if (rule.questionType != null) 1 else 0) +
            (if (rule.difficulty != null) 1 else 0)
    }

    val result = mutableMapOf<Int, RuleValidationStatus>()

    fun RuleKey.matches(bucket: InventoryBucketKey): Boolean {
        return (topicId == null || topicId == bucket.topicId) &&
            (lessonIds.isEmpty() || bucket.lessonId in lessonIds) &&
            (questionType == null || questionType == bucket.questionType) &&
            (difficulty == null || difficulty == bucket.difficulty)
    }

    orderedRules.forEachIndexed { index, rule ->
        val ruleKey = RuleKey(
            topicId = rule.topic?.id,
            lessonIds = rule.selectedLessons.map { lesson -> lesson.id }.toSet(),
            questionType = rule.questionType,
            difficulty = rule.difficulty
        )
        val isDuplicate = (ruleOccurrences[ruleKey] ?: 0) > 1
        val matchingBuckets = remainingByBucket.keys.filter { bucket ->
            (remainingByBucket[bucket] ?: 0) > 0 && ruleKey.matches(bucket)
        }
        val available = matchingBuckets.sumOf { remainingByBucket[it] ?: 0 }
        result[rule.localId] = RuleValidationStatus(
            availableCount = available,
            isInsufficient = rule.questionCount > available,
            isDuplicate = isDuplicate
        )

        val laterRuleKeys = orderedRules.drop(index + 1).map {
            RuleKey(
                topicId = it.topic?.id,
                lessonIds = it.selectedLessons.map { lesson -> lesson.id }.toSet(),
                questionType = it.questionType,
                difficulty = it.difficulty
            )
        }
        val prioritizedBuckets = matchingBuckets.sortedBy { bucket ->
            laterRuleKeys.count { it.matches(bucket) }
        }
        var toConsume = rule.questionCount
        for (bucket in prioritizedBuckets) {
            if (toConsume <= 0) break
            val bucketCount = remainingByBucket[bucket] ?: 0
            if (bucketCount > 0) {
                val taken = minOf(toConsume, bucketCount)
                remainingByBucket[bucket] = bucketCount - taken
                toConsume -= taken
            }
        }
    }

    return result
}

fun AddExamUiState.hasInvalidRules(): Boolean {
    val validations = computeRuleValidations()
    return structureItems.filterIsInstance<BlueprintRuleItem>().any { rule ->
        val status = validations[rule.localId]
        rule.questionCount <= 0 || status == null || status.isInsufficient || status.isDuplicate
    }
}

fun AddExamUiState.firstValidationErrorResource(): StringResource? {
    val titleError = ExamFormValidator.validateTitle(title)
    val yearsError = ExamFormValidator.validateTargetYears(selectedYears.map { it.id })
    return when {
        titleError != null -> Res.string.error_exam_title_required
        yearsError != null -> Res.string.error_exam_years_required
        parsedTotalScore() == null -> Res.string.error_exam_score_invalid
        passingScoreValidationError() != null -> passingScoreValidationError()
        startDate == null || startTime == null -> Res.string.error_exam_start_required
        endDate == null || endTime == null -> Res.string.error_exam_end_required
        examType == ExamType.ONLINE && isEndBeforeOrEqualStart() -> Res.string.end_time_must_be_after_start_time
        examType == ExamType.DIRECT_GRADE && isEndBeforeStart() -> Res.string.end_time_must_not_be_before_start_time
        examType == ExamType.ONLINE && durationMinutesValidationError() != null -> durationMinutesValidationError()
        examType == ExamType.ONLINE && resourceUrlValidationError() != null -> resourceUrlValidationError()
        examType == ExamType.ONLINE && structureItems.isEmpty() -> Res.string.error_exam_structure_required
        examType == ExamType.ONLINE && hasInvalidRules() -> Res.string.error_exam_rules_invalid
        examType == ExamType.ONLINE && attendanceBlockingValidationError() != null -> attendanceBlockingValidationError()
        else -> null
    }
}

fun AddExamUiState.isSaveEnabled(): Boolean {
    return firstValidationErrorResource() == null && !isSaving
}

fun AddExamUiState.isEndBeforeStart(): Boolean {
    val sDate = startDate ?: return false
    val sTime = startTime ?: return false
    val eDate = endDate ?: return false
    val eTime = endTime ?: return false
    return LocalDateTime(eDate, eTime) < LocalDateTime(sDate, sTime)
}

fun AddExamUiState.isEndBeforeOrEqualStart(): Boolean {
    val sDate = startDate ?: return false
    val sTime = startTime ?: return false
    val eDate = endDate ?: return false
    val eTime = endTime ?: return false
    return LocalDateTime(eDate, eTime) <= LocalDateTime(sDate, sTime)
}
