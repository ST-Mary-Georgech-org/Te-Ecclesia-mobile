package com.teEcclesia.notifications.presentation.screen.scheduledList

import com.teEcclesia.notifications.domain.model.ScheduledNotificationSummary

interface ScheduledNotificationsInteractionListener {
    fun onClickBack()
    fun onRefresh()
    fun onLoadMore()
    fun onToggleActive(item: ScheduledNotificationSummary, active: Boolean)
    fun onClickEdit(item: ScheduledNotificationSummary)
    fun onClickDelete(item: ScheduledNotificationSummary)
    fun onConfirmDelete()
    fun onDismissDeleteDialog()
}
