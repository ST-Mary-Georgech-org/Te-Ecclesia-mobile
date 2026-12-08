package com.teEcclesia.exams.data.dataSource.remote.dto

import com.teEcclesia.exams.domain.model.AdminBlockedUser
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBlockedUserDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("code")
    val code: String? = null,
    @SerialName("imageUrl")
    val imageUrl: String? = null,
    @SerialName("deaconsSchoolLevelName")
    val deaconsSchoolLevelName: String? = null,
    @SerialName("deaconsSchoolYearName")
    val deaconsSchoolYearName: String? = null
)

fun AdminBlockedUserDto.toDomain() = AdminBlockedUser(
    id = id,
    name = name,
    code = code?.ifEmpty { null },
    imageUrl = imageUrl?.ifEmpty { null },
    deaconsSchoolLevelName = deaconsSchoolLevelName?.ifEmpty { null },
    deaconsSchoolYearName = deaconsSchoolYearName?.ifEmpty { null }
)
