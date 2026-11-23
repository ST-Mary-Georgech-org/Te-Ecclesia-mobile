package com.teEcclesia.identity.presentation.screen.pendingApproval

import com.teEcclesia.designsystem.components.button.AppButtonState
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.identity.api.AdminControlRoute
import com.teEcclesia.identity.api.LoginRoute
import com.teEcclesia.identity.api.ProfileRoute
import com.teEcclesia.identity.api.SignUpRoute
import com.teEcclesia.identity.domain.model.UserStatus
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.identity.domain.repository.AuthenticationRepository
import com.teEcclesia.identity.domain.repository.ProfileRepository
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.error_occurred

class PendingApprovalViewModel(
    private val authenticationRepository: AuthenticationRepository,
    private val profileRepository: ProfileRepository,
) : BaseViewModel<PendingApprovalScreenState>(PendingApprovalScreenState()), PendingApprovalInteractionListener {

    override fun onClickLogout() {
        tryToCall(
            onStart = { updateState { copy(actionButtonState = AppButtonState.Loading) } },
            block = { authenticationRepository.clearAuthTokens() },
            onSuccess = {
                resetTo(LoginRoute)
            },
            onError = {
                resetTo(LoginRoute)
            },
            onEnd = { updateState { copy(actionButtonState = AppButtonState.Enabled) } }
        )
    }

    override fun onClickEditRequest() {
        resetTo(listOf(LoginRoute, SignUpRoute(isEditMode = true)))
    }

    override fun onRefresh() {
        tryToCall(
            onStart = { updateState { copy(isRefreshing = true) } },
            block = { profileRepository.getRegistrationProfile() },
            onSuccess = { profile ->
                when (profile.status) {
                    UserStatus.APPROVED -> resetTo(
                        if (profile.role == UserRole.ADMIN) AdminControlRoute else ProfileRoute,
                        forceNavigate = true
                    )
                    UserStatus.REJECTED,
                    UserStatus.BANNED -> {
                        launch { authenticationRepository.clearAuthTokens() }
                        resetTo(LoginRoute, forceNavigate = true)
                    }
                    UserStatus.PROFILE_INCOMPLETE,
                    UserStatus.UNVERIFIED -> resetTo(SignUpRoute(), forceNavigate = true)
                    UserStatus.PENDING_APPROVAL -> { }
                }
            },
            onEnd = { updateState { copy(isRefreshing = false) } },
            onError = {
                showSnackBar(
                    title = UiText.StringRes(Res.string.error_occurred),
                    message = getLocalizedErrorMessage(it),
                    isSuccess = false
                )
            }
        )
    }
}
