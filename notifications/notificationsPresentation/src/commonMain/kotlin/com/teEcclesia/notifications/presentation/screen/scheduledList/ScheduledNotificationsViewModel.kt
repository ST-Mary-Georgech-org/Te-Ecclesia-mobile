package com.teEcclesia.notifications.presentation.screen.scheduledList

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.notifications.api.EditScheduledNotificationRoute
import com.teEcclesia.notifications.domain.model.ScheduledNotificationSummary
import com.teEcclesia.notifications.domain.repository.NotificationRepository
import com.teEcclesia.notifications.presentation.screen.adminSend.AdminSendNotificationViewModel.Companion.SCHEDULED_NOTIFICATION_SAVED
import com.teEcclesia.notifications.presentation.util.toPagedData
import com.teEcclesia.shared.domain.utils.PageQuery
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_delete_scheduled_notification
import teecclesia.designsystem.generated.resources.failed_to_load_scheduled_notifications
import teecclesia.designsystem.generated.resources.failed_to_toggle_scheduled_notification

class ScheduledNotificationsViewModel(
    private val notificationRepository: NotificationRepository
) : BaseViewModel<ScheduledNotificationsUiState>(ScheduledNotificationsUiState()),
    ScheduledNotificationsInteractionListener {

    private val paginator = createPaginator(
        initialKey = 0,
        loadPage = { page ->
            notificationRepository.getScheduledNotifications(
                PageQuery(page = page, size = PAGE_SIZE)
            ).toPagedData()
        },
        onSuccess = { paged ->
            updateState { current ->
                current.copy(
                    items = current.items + paged.data,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = false
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.items.isEmpty() && !current.isRefreshing) {
                    current.copy(isLoading = loading)
                } else if (!current.isRefreshing) {
                    current.copy(isLoadingMore = loading)
                } else {
                    current
                }
            }
        },
        onError = { throwable ->
            val hadItems = state.value.items.isNotEmpty()
            updateState {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isError = !hadItems
                )
            }
            if (hadItems) {
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_scheduled_notifications),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        },
        onReset = {
            updateState { it.copy(items = emptyList(), isError = false) }
        }
    )

    init {
        paginator.loadNextItems()
        observeRefreshResult()
    }

    private fun observeRefreshResult() {
        tryToCollect(
            block = { getResult<Boolean>(SCHEDULED_NOTIFICATION_SAVED, consume = true) },
            onEach = { saved ->
                if (saved == true) {
                    onRefresh()
                }
            },
            onError = {}
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        paginator.reset()
    }

    override fun onLoadMore() {
        paginator.loadNextItems()
    }

    override fun onToggleActive(item: ScheduledNotificationSummary, active: Boolean) {
        if (item.id in state.value.togglingIds) return
        tryToCall(
            onStart = { updateState { copy(togglingIds = togglingIds + item.id) } },
            block = { notificationRepository.toggleScheduledNotification(item.id, active) },
            onSuccess = { updated ->
                updateState { current ->
                    current.copy(
                        items = current.items.map { if (it.id == updated.id) updated else it }
                    )
                }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_toggle_scheduled_notification),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(togglingIds = togglingIds - item.id) } }
        )
    }

    override fun onClickEdit(item: ScheduledNotificationSummary) {
        navigate(EditScheduledNotificationRoute(item.id))
    }

    override fun onClickDelete(item: ScheduledNotificationSummary) {
        updateState { copy(pendingDeleteItem = item) }
    }

    override fun onDismissDeleteDialog() {
        updateState { copy(pendingDeleteItem = null) }
    }

    override fun onConfirmDelete() {
        val target = state.value.pendingDeleteItem ?: return
        if (state.value.isDeleting) return
        tryToCall(
            onStart = { updateState { copy(isDeleting = true) } },
            block = { notificationRepository.deleteScheduledNotification(target.id) },
            onSuccess = {
                updateState { current ->
                    current.copy(
                        items = current.items.filterNot { it.id == target.id },
                        pendingDeleteItem = null
                    )
                }
            },
            onError = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_scheduled_notification),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            },
            onEnd = { updateState { copy(isDeleting = false) } }
        )
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
