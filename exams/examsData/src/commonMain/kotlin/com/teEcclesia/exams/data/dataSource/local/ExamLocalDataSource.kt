package com.teEcclesia.exams.data.dataSource.local

import com.russhwolf.settings.Settings
import com.teEcclesia.exams.data.dataSource.local.db.ExamDraftDao
import com.teEcclesia.exams.data.dataSource.local.db.toDomain
import com.teEcclesia.exams.data.dataSource.local.db.toEntity
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.LocalExamDraftStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ExamLocalDataSource(
    private val examDraftDao: ExamDraftDao,
    private val settings: Settings,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
) {
    suspend fun getDraft(examId: Long): LocalExamDraft? = withContext(Dispatchers.IO) {
        examDraftDao.getDraft(userId = currentUserId(), examId = examId)?.toDomain(json)
    }

    suspend fun getPendingSubmissionDrafts(): List<LocalExamDraft> = withContext(Dispatchers.IO) {
        examDraftDao.getDraftsByStatus(
            userId = currentUserId(),
            status = LocalExamDraftStatus.READY_TO_SUBMIT
        ).mapNotNull { it.toDomain(json) }
    }

    suspend fun saveDraft(draft: LocalExamDraft) = withContext(Dispatchers.IO) {
        val userId = currentUserId()
        examDraftDao.upsertDraft(draft.toEntity(effectiveUserId = userId, json = json))
    }

    suspend fun clearDraft(examId: Long, attemptId: String) = withContext(Dispatchers.IO) {
        examDraftDao.deleteDraft(
            userId = currentUserId(),
            examId = examId,
            attemptId = attemptId
        )
    }

    suspend fun clearStaleInProgressDrafts(inactiveExamIds: Set<Long>) = withContext(Dispatchers.IO) {
        if (inactiveExamIds.isEmpty()) return@withContext
        examDraftDao.deleteDraftsByExamIdsAndStatus(
            userId = currentUserId(),
            examIds = inactiveExamIds.toList(),
            status = LocalExamDraftStatus.IN_PROGRESS
        )
    }

    private fun currentUserId(): String {
        val rawProfile = settings.getString(KEY_CACHED_PROFILE_JSON, "")
        if (rawProfile.isNotBlank()) {
            try {
                val code = json.parseToJsonElement(rawProfile)
                    .jsonObject["code"]
                    ?.jsonPrimitive
                    ?.content
                if (!code.isNullOrBlank()) return code
            } catch (_: SerializationException) {
            } catch (_: IllegalArgumentException) {
            }
        }
        return DEFAULT_USER_KEY
    }

    private companion object {
        const val KEY_CACHED_PROFILE_JSON = "cached_profile_json"
        const val DEFAULT_USER_KEY = "default"
    }
}
