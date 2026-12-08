package com.teEcclesia.notifications.data.dataSource.remote.dto

import com.teEcclesia.notifications.domain.model.ScheduledNotificationTargetUser
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduledNotificationTargetUserDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("role")
    val role: UserRole,
    @SerialName("stageName")
    val stageName: String? = null,
    @SerialName("yearName")
    val yearName: String? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("imageUrl")
    val imageUrl: String? = null
)

fun ScheduledNotificationTargetUserDto.toDomain() = ScheduledNotificationTargetUser(
    id = id,
    name = name,
    role = role,
    stageName = stageName?.ifEmpty { null },
    yearName = yearName?.ifEmpty { null },
    code = code?.ifEmpty { null },
    imageUrl = imageUrl?.ifEmpty { null }
)
