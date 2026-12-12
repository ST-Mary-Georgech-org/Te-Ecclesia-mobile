package com.teEcclesia.exams.data.dataSource.local.db

import com.teEcclesia.exams.data.dataSource.local.LocalExamAnswerDto
import com.teEcclesia.exams.data.dataSource.local.toDomain
import com.teEcclesia.exams.data.dataSource.local.toDto
import com.teEcclesia.exams.data.dataSource.remote.dto.TakeExamDto
import com.teEcclesia.exams.data.dataSource.remote.dto.toDomain
import com.teEcclesia.exams.data.dataSource.remote.dto.toDto
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.shared.domain.utils.toLocalDateTimeOrDefault
import com.teEcclesia.shared.domain.utils.toUtcInstant
import kotlinx.serialization.json.Json

fun ExamDraftEntity.toDomain(json: Json): LocalExamDraft? {
    val takeExamDto = try {
        json.decodeFromString<TakeExamDto>(examJson)
    } catch (_: IllegalArgumentException) {
        return null
    }
    val answersMap = try {
        json.decodeFromString<Map<Long, LocalExamAnswerDto>>(answersJson)
    } catch (_: IllegalArgumentException) {
        emptyMap()
    }
    return LocalExamDraft(
        userId = userId,
        exam = takeExamDto.toDomain(),
        answers = answersMap.mapValues { it.value.toDomain() },
        backgroundLeaveCount = backgroundLeaveCount,
        killCount = killCount,
        isSessionActive = isSessionActive,
        status = status,
        pendingSubmissionReason = pendingSubmissionReason,
        pendingSubmittedAt = pendingSubmittedAt?.toLocalDateTimeOrDefault(),
        resourceLinkOpenedAt = resourceLinkOpenedAt?.toLocalDateTimeOrDefault(),
        resourceLinkCopiedAt = resourceLinkCopiedAt?.toLocalDateTimeOrDefault(),
        lastUpdatedAt = lastUpdatedAt.toLocalDateTimeOrDefault()
    )
}

fun LocalExamDraft.toEntity(effectiveUserId: String, json: Json): ExamDraftEntity {
    val resolvedUserId = userId.ifEmpty { effectiveUserId }
    val answersDtoMap = answers.mapValues { it.value.toDto() }
    return ExamDraftEntity(
        userId = resolvedUserId,
        examId = exam.id,
        attemptId = exam.attemptId,
        examJson = json.encodeToString(exam.toDto()),
        answersJson = json.encodeToString(answersDtoMap),
        backgroundLeaveCount = backgroundLeaveCount,
        killCount = killCount,
        isSessionActive = isSessionActive,
        status = status,
        pendingSubmissionReason = pendingSubmissionReason,
        pendingSubmittedAt = pendingSubmittedAt?.toUtcInstant()?.toString(),
        resourceLinkOpenedAt = resourceLinkOpenedAt?.toUtcInstant()?.toString(),
        resourceLinkCopiedAt = resourceLinkCopiedAt?.toUtcInstant()?.toString(),
        lastUpdatedAt = lastUpdatedAt.toUtcInstant().toString()
    )
}
