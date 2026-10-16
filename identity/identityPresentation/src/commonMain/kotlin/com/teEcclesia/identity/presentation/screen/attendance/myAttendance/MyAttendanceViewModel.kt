package com.teEcclesia.identity.presentation.screen.attendance.myAttendance

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.identity.domain.repository.AttendanceRepository
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.identity.presentation.util.toPagedData
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_load_attendance_history

class MyAttendanceViewModel(
    private val profileRepository: ProfileRepository,
    private val attendanceRepository: AttendanceRepository
) : BaseViewModel<MyAttendanceUiState>(MyAttendanceUiState()), MyAttendanceInteractionListener {

    private val pageSize = 20

    private val historyPaginator = createPaginator(
        loadPage = { page ->
            val selected = state.value.selectedMember
            if (selected?.id == null) {
                attendanceRepository.getMyAttendanceHistory(
                    serviceId = null,
                    page = page,
                    size = pageSize
                ).toPagedData()
            } else {
                attendanceRepository.getUserAttendanceHistory(
                    userId = selected.id,
                    serviceId = null,
                    page = page,
                    size = pageSize
                ).toPagedData()
            }
        },
        onSuccess = { items ->
            updateState { current ->
                current.copy(
                    isLoading = false,
                    isPagingLoading = false,
                    isRefreshing = false,
                    history = current.history + items.data,
                    totalItems = items.totalItems,
                    isLastPage = items.isLastPage
                )
            }
        },
        onLoadUpdated = { loading ->
            updateState { current ->
                if (current.history.isEmpty() && !current.isRefreshing) {
                    current.copy(isLoading = loading)
                } else if (!current.isRefreshing) {
                    current.copy(isPagingLoading = loading)
                } else {
                    current
                }
            }
        },
        onReset = {
            updateState { it.copy(history = emptyList(), isLastPage = false) }
        },
        onError = { throwable ->
            updateState { current ->
                current.copy(
                    isLoading = false,
                    isPagingLoading = false,
                    isRefreshing = false
                )
            }
            throwable?.let { t ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_attendance_history),
                    message = getLocalizedErrorMessage(t),
                    isSuccess = false
                )
            }
        }
    )

    init {
        loadProfileAndMembers()
    }

    private fun loadProfileAndMembers() {
        updateState { it.copy(isLoadingMembers = true) }
        tryToCall(
            block = { profileRepository.getRegistrationProfile() },
            onSuccess = { profile ->
                val parentMember = MyAttendanceMemberUi(
                    id = null,
                    name = profile.firstName,
                    imageUrl = profile.imageUrl,
                    isParent = true
                )
                val children = profile.parentProfile?.children?.map { child ->
                    MyAttendanceMemberUi(
                        id = child.id,
                        name = child.name,
                        imageUrl = child.imageUrl,
                        isParent = false
                    )
                } ?: emptyList()

                val membersList = if (children.isNotEmpty()) {
                    listOf(parentMember) + children
                } else {
                    emptyList()
                }

                updateState { current ->
                    current.copy(
                        members = membersList,
                        selectedMember = current.selectedMember ?: parentMember,
                        isLoadingMembers = false
                    )
                }
                historyPaginator.reset()
            },
            onError = {
                updateState { it.copy(isLoadingMembers = false) }
                val defaultParent = MyAttendanceMemberUi(
                    id = null,
                    name = "",
                    imageUrl = null,
                    isParent = true
                )
                updateState { it.copy(selectedMember = it.selectedMember ?: defaultParent) }
                historyPaginator.reset()
            }
        )
    }

    override fun onSelectMember(member: MyAttendanceMemberUi) {
        if (state.value.selectedMember == member) return
        updateState { it.copy(selectedMember = member, history = emptyList(), totalItems = 0) }
        historyPaginator.reset()
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        loadProfileAndMembers()
    }

    override fun onLoadMore() {
        if (!state.value.isLastPage && !state.value.isPagingLoading && !state.value.isLoading) {
            historyPaginator.loadNextItems()
        }
    }
}
