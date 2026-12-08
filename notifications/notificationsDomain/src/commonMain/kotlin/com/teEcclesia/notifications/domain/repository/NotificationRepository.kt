package com.teEcclesia.notifications.domain.repository

import com.teEcclesia.notifications.domain.model.AdminSendNotificationParam
import com.teEcclesia.notifications.domain.model.NotificationResponse
import com.teEcclesia.notifications.domain.model.ScheduledNotificationDetail
import com.teEcclesia.notifications.domain.model.ScheduledNotificationParam
import com.teEcclesia.notifications.domain.model.ScheduledNotificationSummary
import com.teEcclesia.shared.domain.utils.PagedData
import com.teEcclesia.shared.domain.utils.PageQuery

interface NotificationRepository {
    suspend fun getAllNotifications(pageQuery: PageQuery): PagedData<NotificationResponse>
    suspend fun getUnreadCount(): Long
    suspend fun markAllAsRead()
    suspend fun sendAdminNotification(param: AdminSendNotificationParam)
    suspend fun deleteNotification(id: String)
    suspend fun getScheduledNotifications(pageQuery: PageQuery): PagedData<ScheduledNotificationSummary>
    suspend fun getScheduledNotificationById(id: Long): ScheduledNotificationDetail
    suspend fun createScheduledNotification(param: ScheduledNotificationParam): ScheduledNotificationDetail
    suspend fun updateScheduledNotification(id: Long, param: ScheduledNotificationParam): ScheduledNotificationDetail
    suspend fun toggleScheduledNotification(id: Long, active: Boolean): ScheduledNotificationSummary
    suspend fun deleteScheduledNotification(id: Long)
}

