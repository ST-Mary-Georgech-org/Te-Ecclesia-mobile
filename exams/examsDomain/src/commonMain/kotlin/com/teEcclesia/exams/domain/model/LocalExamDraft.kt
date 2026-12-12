package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class LocalExamDraft(
    val userId: String,
    val exam: TakeExam,
    val answers: Map<Long, LocalExamAnswer>,
    val backgroundLeaveCount: Int,
    val killCount: Int,
    val isSessionActive: Boolean,
    val status: LocalExamDraftStatus,
    val pendingSubmissionReason: ExamSubmissionReason?,
    val pendingSubmittedAt: LocalDateTime?,
    val resourceLinkOpenedAt: LocalDateTime?,
    val resourceLinkCopiedAt: LocalDateTime?,
    val lastUpdatedAt: LocalDateTime
)
