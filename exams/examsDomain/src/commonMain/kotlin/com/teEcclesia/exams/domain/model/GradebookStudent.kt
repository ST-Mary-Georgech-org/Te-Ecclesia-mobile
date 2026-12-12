package com.teEcclesia.exams.domain.model

import kotlinx.datetime.LocalDateTime

data class GradebookStudent(
    val studentId: String,
    val studentName: String,
    val studentCode: String?,
    val deaconsYearName: String?,
    val status: GradebookStudentStatus,
    val attemptId: String?,
    val entrySource: AttemptEntrySource?,
    val score: Double?,
    val maxScore: Double,
    val percentage: Double?,
    val passed: Boolean?,
    val graderNotes: String?,
    val submittedAt: LocalDateTime?,
    val gradedAt: LocalDateTime?,
    val gradedByName: String?,
    val examResourceUrl: String?,
    val resourceLinkOpenedAt: LocalDateTime?,
    val resourceLinkCopiedAt: LocalDateTime?
)
