package com.teEcclesia.identity.presentation.di

import com.teEcclesia.identity.presentation.screen.academicYear.AcademicYearSettingsViewModel
import com.teEcclesia.identity.presentation.screen.attendance.events.EventsListViewModel
import com.teEcclesia.identity.presentation.screen.attendance.history.AttendanceHistoryViewModel
import com.teEcclesia.identity.presentation.screen.attendance.myAttendance.MyAttendanceViewModel
import com.teEcclesia.identity.presentation.screen.attendance.register.AttendanceRegisterViewModel
import com.teEcclesia.identity.presentation.screen.attendance.services.ServicesListViewModel
import com.teEcclesia.identity.presentation.screen.login.LoginViewModel
import com.teEcclesia.identity.presentation.screen.pendingApproval.PendingApprovalViewModel
import com.teEcclesia.identity.presentation.screen.profile.ProfileViewModel
import com.teEcclesia.identity.presentation.screen.register.RegisterViewModel
import com.teEcclesia.identity.presentation.screen.requests.RegistrationRequestsViewModel
import com.teEcclesia.identity.presentation.screen.resetPassword.createNewPassword.CreateNewPasswordViewModel
import com.teEcclesia.identity.presentation.screen.resetPassword.forgotPassword.ForgotPasswordViewModel
import com.teEcclesia.identity.presentation.screen.resetPassword.verifyEmail.VerifyEmailResetPasswordViewModel
import com.teEcclesia.identity.presentation.screen.resetPassword.verifyPhone.VerifyPhoneResetPasswordViewModel
import com.teEcclesia.identity.presentation.screen.reviewRequest.ReviewAndEditRequestViewModel
import com.teEcclesia.identity.presentation.screen.usersSearch.UsersSearchViewModel
import com.teEcclesia.identity.presentation.screen.areaSuggestion.AreaSuggestionsSettingsViewModel
import com.teEcclesia.identity.presentation.screen.deletionRequests.DeletionRequestsViewModel
import com.teEcclesia.identity.presentation.screen.reviewDeletionRequest.ReviewDeletionRequestViewModel
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.ViewProfileDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val identityScreensModule = module {
    viewModelOf(::AcademicYearSettingsViewModel)
    viewModelOf(::AreaSuggestionsSettingsViewModel)
    viewModelOf(::LoginViewModel)
    viewModel { parameters ->
        RegisterViewModel(
            isEditMode = parameters.get<Boolean>(),
            registerRepository = get(),
            lookupRepository = get(),
            authenticationRepository = get(),
            authorizationService = get(),
            profileRepository = get(),
            appFlavorConfig = get()
        )
    }
    viewModelOf(::PendingApprovalViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::RegistrationRequestsViewModel)
    viewModelOf(::DeletionRequestsViewModel)
    viewModel { parameters ->
        ReviewDeletionRequestViewModel(
            route = parameters.get(),
            profileRepository = get()
        )
    }
    viewModelOf(::UsersSearchViewModel)
    viewModel {
        ServicesListViewModel(
            attendanceRepository = get(),
            lookupRepository = get(),
            authorizationService = get()
        )
    }
    viewModel { parameters ->
        EventsListViewModel(
            serviceId = parameters.get(),
            serviceName = parameters.get(),
            isResponsible = parameters.get(),
            attendanceRepository = get()
        )
    }
    viewModel { parameters ->
        AttendanceRegisterViewModel(
            eventId = parameters.get(),
            serviceName = parameters.get(),
            eventName = parameters.get(),
            isResponsible = parameters.get(),
            attendanceRepository = get()
        )
    }
    viewModel { parameters ->
        AttendanceHistoryViewModel(
            userId = parameters.get(),
            userName = parameters.getOrNull<String>() ?: "",
            attendanceRepository = get()
        )
    }
    viewModelOf(::MyAttendanceViewModel)

    viewModel { parameters ->
        ReviewAndEditRequestViewModel(
            userId = parameters.getOrNull<String>(),
            isFromSearch = parameters.getOrNull<Boolean>() ?: false,
            profileRepository = get(),
            registerRepository = get(),
            lookupRepository = get(),
            authorizationService = get(),
            appFlavorConfig = get()
        )
    }
    viewModel { parameters ->
        ViewProfileDetailsViewModel(
            userId = parameters.getOrNull<String>(),
            profileRepository = get(),
            appFlavorConfig = get()
        )
    }
    viewModel { parameters ->
        ForgotPasswordViewModel(
            initialKey = parameters.getOrNull<String>() ?: "",
            resetPasswordRepository = get()
        )
    }
    viewModel { parameters ->
        VerifyPhoneResetPasswordViewModel(
            phone = parameters.get(),
            token = parameters.get(),
            link = parameters.get(),
            isDeletedAccount = parameters.getOrNull<Boolean>() ?: false,
            resetPasswordRepository = get()
        )
    }
    viewModel { parameters ->
        VerifyEmailResetPasswordViewModel(
            email = parameters.get(),
            isDeletedAccount = parameters.getOrNull<Boolean>() ?: false,
            resetPasswordRepository = get()
        )
    }
    viewModel { parameters ->
        CreateNewPasswordViewModel(
            key = parameters.get(),
            otp = parameters.get(),
            isPhone = parameters.get(),
            isDeletedAccount = parameters.getOrNull<Boolean>() ?: false,
            resetPasswordRepository = get()
        )
    }
}
