package com.teEcclesia.identity.presentation.screen.adminControl

import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.exams.api.AdminExamManagersRoute
import com.teEcclesia.materials.api.AdminStorageUsageRoute
import com.teEcclesia.identity.api.AcademicYearSettingsRoute
import com.teEcclesia.identity.api.AddUserRoute
import com.teEcclesia.identity.api.AttendanceServicesRoute
import com.teEcclesia.identity.api.DeaconsSchoolLevelsSettingsRoute
import com.teEcclesia.identity.api.DeaconsSchoolYearsSettingsRoute
import com.teEcclesia.identity.api.DeletionRequestsRoute
import com.teEcclesia.identity.api.EditSuggestionsRoute
import com.teEcclesia.identity.api.UsersSearchRoute
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.identity.presentation.screen.academicYear.AcademicYearSettingsViewModel.Companion.KEY_UPDATED_ACADEMIC_YEAR
import com.teEcclesia.notifications.api.NotificationsRoute
import com.teEcclesia.notifications.api.SendNotificationRoute
import com.teEcclesia.notifications.domain.repository.NotificationRepository
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.couldnt_refresh_data

class AdminControlViewModel(
    private val profileRepository: ProfileRepository,
    private val authorizationService: AuthorizationService,
    private val notificationRepository: NotificationRepository
) : BaseViewModel<AdminControlUiState>(AdminControlUiState()), AdminControlInteractionListener {

    init {
        loadAcademicYear()
        loadDeletionRequestsCount()
        loadUnreadNotificationsCount()
        checkPermissions()
        listenForUpdatedAcademicYear()
    }

    private fun checkPermissions() {
        val canSearch = authorizationService.canSearchUsers()
        val canAdd = authorizationService.canAddStudent()
        updateState {
            copy(
                canAddUser = canAdd,
                canSearchUsers = canSearch
            )
        }
    }

    private fun listenForUpdatedAcademicYear() {
        launch {
            getResult<String>(KEY_UPDATED_ACADEMIC_YEAR, consume = true).collect { updatedYear ->
                if (!updatedYear.isNullOrBlank()) {
                    updateState { copy(currentAcademicYear = updatedYear) }
                }
            }
        }
    }

    fun loadAcademicYear() {
        tryToCall(
            block = { profileRepository.getCurrentAcademicYear() },
            onSuccess = { year ->
                updateState { copy(currentAcademicYear = year.toString()) }
            },
            onError = { }
        )
    }

    fun loadDeletionRequestsCount() {
        tryToCall(
            block = { profileRepository.getDeletionRequestCount() },
            onSuccess = { count ->
                updateState { copy(deletionRequestsCount = count) }
            },
            onError = { }
        )
    }

    fun loadUnreadNotificationsCount() {
        tryToCall(
            block = { notificationRepository.getUnreadCount() },
            onSuccess = { count ->
                updateState { copy(unreadNotificationsCount = count) }
            },
            onError = { }
        )
    }

    override fun onClickNotifications() {
        navigate(NotificationsRoute)
    }

    override fun onClickEditAcademicYear() {
        navigate(AcademicYearSettingsRoute)
    }

    override fun onClickSendNotification() {
        navigate(SendNotificationRoute)
    }

    override fun onClickDeletionRequests() {
        navigate(DeletionRequestsRoute)
    }

    override fun onClickSearchUsers() {
        navigate(UsersSearchRoute())
    }

    override fun onClickAddUser() {
        navigate(AddUserRoute)
    }

    override fun onClickManageDeaconsLevels() {
        navigate(DeaconsSchoolLevelsSettingsRoute)
    }

    override fun onClickManageDeaconsYears() {
        navigate(DeaconsSchoolYearsSettingsRoute)
    }

    override fun onClickExamManagers() {
        navigate(AdminExamManagersRoute)
    }

    override fun onClickMaterialsStorage() {
        navigate(AdminStorageUsageRoute)
    }

    override fun onClickEditSuggestions() {
        navigate(EditSuggestionsRoute)
    }

    override fun onClickAttendance() {
        navigate(AttendanceServicesRoute)
    }

    override fun onRefresh() {
        if (!state.value.isRefreshing) {
            updateState { copy(isRefreshing = true) }
            checkPermissions()
            loadUnreadNotificationsCount()
            loadAcademicYear()
            tryToCall(
                block = { profileRepository.getDeletionRequestCount() },
                onSuccess = { count ->
                    updateState { copy(deletionRequestsCount = count) }
                },
                onError = {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.couldnt_refresh_data),
                        isSuccess = false
                    )
                },
                onEnd = { updateState { copy(isRefreshing = false) } }
            )
        }
    }
}
