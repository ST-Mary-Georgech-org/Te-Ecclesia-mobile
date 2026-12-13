package com.teEcclesia.exams.domain.model

data class ExamManager(
    val userId: String,
    val code: String?,
    val displayName: String,
    val fullName: String,
    val phone: String,
    val email: String?,
    val imageUrl: String?,
    val canManageExams: Boolean,
    val canManageMaterials: Boolean,
    val canManageAllExamLevels: Boolean,
    val responsibleDeaconsSchoolLevels: List<ExamManagerLevelSummary>
)
