package com.teEcclesia.notifications.presentation.api

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.teEcclesia.notifications.api.EditScheduledNotificationRoute
import com.teEcclesia.notifications.api.NotificationsFeatureApi
import com.teEcclesia.notifications.api.NotificationsRoute
import com.teEcclesia.notifications.api.ScheduledNotificationsRoute
import com.teEcclesia.notifications.api.SendNotificationRoute
import com.teEcclesia.notifications.presentation.screen.NotificationsScreen
import com.teEcclesia.notifications.presentation.screen.adminSend.AdminSendNotificationScreen
import com.teEcclesia.notifications.presentation.screen.scheduledList.ScheduledNotificationsScreen

class NotificationsFeatureApiImpl : NotificationsFeatureApi {
    override fun invoke(): (NavKey) -> NavEntry<NavKey> {
        return entryProvider {
            entry<NotificationsRoute> { NotificationsScreen() }
            entry<SendNotificationRoute> { AdminSendNotificationScreen() }
            entry<ScheduledNotificationsRoute> { ScheduledNotificationsScreen() }
            entry<EditScheduledNotificationRoute> { key ->
                AdminSendNotificationScreen(scheduledNotificationId = key.scheduledNotificationId)
            }
        }
    }
}
