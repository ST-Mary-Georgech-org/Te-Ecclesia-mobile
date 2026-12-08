package com.teEcclesia.notifications.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object NotificationsRoute : NavKey

@Serializable
data object SendNotificationRoute : NavKey

@Serializable
data object ScheduledNotificationsRoute : NavKey

@Serializable
data class EditScheduledNotificationRoute(
    val scheduledNotificationId: Long
) : NavKey
