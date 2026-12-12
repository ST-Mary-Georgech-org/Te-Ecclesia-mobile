package com.teEcclesia.exams.data.dataSource.local.db

import androidx.room.Entity
import com.teEcclesia.exams.domain.model.ExamSubmissionReason
import com.teEcclesia.exams.domain.model.LocalExamDraftStatus

@Entity(
    tableName = "exam_drafts",
    primaryKeys = ["userId", "examId"]
)
data class ExamDraftEntity(
    val userId: String,
    val examId: Long,
    val attemptId: String,
    val examJson: String,
    val answersJson: String,
    val backgroundLeaveCount: Int,
    val killCount: Int,
    val isSessionActive: Boolean,
    val status: LocalExamDraftStatus,
    val pendingSubmissionReason: ExamSubmissionReason?,
    val pendingSubmittedAt: String?,
    val resourceLinkOpenedAt: String?,
    val resourceLinkCopiedAt: String?,
    val lastUpdatedAt: String
)
