package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.ExamManager
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExamManagerDto(
    @SerialName("userId")
    val userId: String,
    @SerialName("code")
    val code: String?,
    @SerialName("displayName")
    val displayName: String,
    @SerialName("fullName")
    val fullName: String,
    @SerialName("phone")
    val phone: String,
    @SerialName("email")
    val email: String?,
    @SerialName("imageUrl")
    val imageUrl: String?,
    @SerialName("canManageExams")
    val canManageExams: Boolean,
    @SerialName("canManageMaterials")
    val canManageMaterials: Boolean = false,
    @SerialName("canManageAllExamLevels")
    val canManageAllExamLevels: Boolean,
    @SerialName("responsibleDeaconsSchoolLevels")
    val responsibleDeaconsSchoolLevels: List<ExamManagerLevelSummaryDto>
)

fun ExamManagerDto.toDomain() = ExamManager(
    userId = userId,
    code = code?.ifEmpty { null },
    displayName = displayName,
    fullName = fullName,
    phone = phone,
    email = email?.ifEmpty { null },
    imageUrl = imageUrl?.ifEmpty { null },
    canManageExams = canManageExams,
    canManageMaterials = canManageMaterials,
    canManageAllExamLevels = canManageAllExamLevels,
    responsibleDeaconsSchoolLevels = responsibleDeaconsSchoolLevels.map { it.toDomain() }
)
