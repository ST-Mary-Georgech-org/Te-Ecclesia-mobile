package com.teEcclesia.notifications.domain.model

import com.teEcclesia.shared.domain.model.UserRole

data class ScheduledNotificationTargetUser(
    val id: String,
    val name: String,
    val role: UserRole,
    val stageName: String?,
    val yearName: String?,
    val code: String?,
    val imageUrl: String?
)
