package com.teEcclesia.exams.data.dataSource.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.teEcclesia.exams.domain.model.LocalExamDraftStatus

@Dao
interface ExamDraftDao {

    @Query("SELECT * FROM exam_drafts WHERE userId = :userId AND examId = :examId LIMIT 1")
    suspend fun getDraft(userId: String, examId: Long): ExamDraftEntity?

    @Query("SELECT * FROM exam_drafts WHERE userId = :userId AND status = :status")
    suspend fun getDraftsByStatus(
        userId: String,
        status: LocalExamDraftStatus
    ): List<ExamDraftEntity>

    @Upsert
    suspend fun upsertDraft(entity: ExamDraftEntity)

    @Query("DELETE FROM exam_drafts WHERE userId = :userId AND examId = :examId AND attemptId = :attemptId")
    suspend fun deleteDraft(userId: String, examId: Long, attemptId: String)

    @Query(
        "DELETE FROM exam_drafts WHERE userId = :userId AND examId IN (:examIds) AND status = :status"
    )
    suspend fun deleteDraftsByExamIdsAndStatus(
        userId: String,
        examIds: List<Long>,
        status: LocalExamDraftStatus
    )
}
