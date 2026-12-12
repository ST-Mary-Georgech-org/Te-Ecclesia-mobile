package com.teEcclesia.identity.presentation.api

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.teEcclesia.identity.api.AddUserRoute
import com.teEcclesia.identity.api.AttendanceEventsRoute
import com.teEcclesia.identity.api.AttendanceExportRoute
import com.teEcclesia.identity.api.AttendanceRegisterRoute
import com.teEcclesia.identity.api.AttendanceServicesRoute
import com.teEcclesia.identity.api.AttendanceHistoryRoute
import com.teEcclesia.identity.api.MyAttendanceRoute
import com.teEcclesia.identity.api.CreateNewPasswordRoute
import com.teEcclesia.identity.api.ForgotPasswordRoute
import com.teEcclesia.identity.api.IdentityFeatureApi
import com.teEcclesia.identity.api.LoginRoute
import com.teEcclesia.identity.api.PendingApprovalRoute
import com.teEcclesia.identity.api.AdminControlRoute
import com.teEcclesia.identity.api.ProfileRoute
import com.teEcclesia.identity.presentation.screen.adminControl.AdminControlScreen
import com.teEcclesia.identity.api.RegistrationRequestsRoute
import com.teEcclesia.identity.api.ReviewAndEditRequestRoute
import com.teEcclesia.identity.api.EditUserRoute
import com.teEcclesia.identity.api.SignUpRoute
import com.teEcclesia.identity.api.UsersSearchRoute
import com.teEcclesia.identity.api.AcademicYearSettingsRoute
import com.teEcclesia.identity.api.DeaconsSchoolLevelsSettingsRoute
import com.teEcclesia.identity.api.DeaconsSchoolYearsSettingsRoute
import com.teEcclesia.identity.api.EditSuggestionsRoute
import com.teEcclesia.identity.api.VerifyEmailResetPasswordRoute
import com.teEcclesia.identity.api.VerifyPhoneResetPasswordRoute
import com.teEcclesia.identity.presentation.screen.academicYear.AcademicYearSettingsScreen
import com.teEcclesia.identity.presentation.screen.areaSuggestion.AreaSuggestionsSettingScreen
import com.teEcclesia.identity.presentation.screen.deaconsLevelsSettings.DeaconsSchoolLevelsSettingsScreen
import com.teEcclesia.identity.presentation.screen.deaconsYearsSettings.DeaconsSchoolYearsSettingsScreen
import com.teEcclesia.identity.presentation.screen.attendance.events.EventsListScreen
import com.teEcclesia.identity.presentation.screen.attendance.export.AttendanceExportScreen
import com.teEcclesia.identity.presentation.screen.attendance.history.AttendanceHistoryScreen
import com.teEcclesia.identity.presentation.screen.attendance.myAttendance.MyAttendanceScreen
import com.teEcclesia.identity.presentation.screen.attendance.register.AttendanceRegisterScreen
import com.teEcclesia.identity.presentation.screen.attendance.services.ServicesListScreen
import com.teEcclesia.identity.presentation.screen.login.LoginScreen
import com.teEcclesia.identity.presentation.screen.pendingApproval.PendingApprovalScreen
import com.teEcclesia.identity.presentation.screen.profile.ProfileScreen
import com.teEcclesia.identity.presentation.screen.register.RegisterScreen
import com.teEcclesia.identity.presentation.screen.requests.RegistrationRequestsScreen
import com.teEcclesia.identity.presentation.screen.resetPassword.createNewPassword.CreateNewPasswordScreen
import com.teEcclesia.identity.presentation.screen.resetPassword.forgotPassword.ForgotPasswordScreen
import com.teEcclesia.identity.presentation.screen.resetPassword.verifyEmail.VerifyEmailResetPasswordScreen
import com.teEcclesia.identity.presentation.screen.resetPassword.verifyPhone.VerifyPhoneResetPasswordScreen
import com.teEcclesia.identity.api.ViewProfileDetailsRoute
import com.teEcclesia.identity.presentation.screen.reviewRequest.ReviewAndEditRequestScreen
import com.teEcclesia.identity.presentation.screen.usersSearch.UsersSearchScreen
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.ViewProfileDetailsScreen

import com.teEcclesia.identity.api.DeletionRequestsRoute
import com.teEcclesia.identity.api.ReviewDeletionRequestRoute
import com.teEcclesia.identity.presentation.screen.deletionRequests.DeletionRequestsScreen
import com.teEcclesia.identity.presentation.screen.reviewDeletionRequest.ReviewDeletionRequestScreen

class IdentityFeatureApiImpl : IdentityFeatureApi {

    override fun invoke(): (NavKey) -> NavEntry<NavKey> {
        return entryProvider {
            entry<LoginRoute> { LoginScreen() }
            entry<SignUpRoute> { route -> RegisterScreen(isEditMode = route.isEditMode) }
            entry<PendingApprovalRoute> { PendingApprovalScreen() }
            entry<ProfileRoute> { ProfileScreen() }
            entry<AdminControlRoute> { AdminControlScreen() }
            entry<RegistrationRequestsRoute> { RegistrationRequestsScreen() }
            entry<DeletionRequestsRoute> { DeletionRequestsScreen() }
            entry<ReviewDeletionRequestRoute> { route -> ReviewDeletionRequestScreen(route = route) }
            entry<ReviewAndEditRequestRoute> { route -> ReviewAndEditRequestScreen(userId = route.userId, isFromSearch = false) }
            entry<EditUserRoute> { route -> ReviewAndEditRequestScreen(userId = route.userId, isFromSearch = true) }
            entry<AddUserRoute> { ReviewAndEditRequestScreen(userId = null, isFromSearch = false) }
            entry<UsersSearchRoute> { route -> UsersSearchScreen(route = route) }
            entry<ForgotPasswordRoute> { route -> ForgotPasswordScreen(initialKey = route.key) }
            entry<VerifyPhoneResetPasswordRoute> { route ->
                VerifyPhoneResetPasswordScreen(
                    phone = route.phone,
                    token = route.token,
                    link = route.link,
                    isDeletedAccount = route.isDeletedAccount
                )
            }
            entry<VerifyEmailResetPasswordRoute> { route ->
                VerifyEmailResetPasswordScreen(
                    email = route.email,
                    isDeletedAccount = route.isDeletedAccount
                )
            }
            entry<CreateNewPasswordRoute> { route ->
                CreateNewPasswordScreen(
                    key = route.key,
                    otp = route.otp,
                    isPhone = route.isPhone,
                    isDeletedAccount = route.isDeletedAccount
                )
            }
            entry<AttendanceServicesRoute> {
                ServicesListScreen()
            }
            entry<AttendanceEventsRoute> { route ->
                EventsListScreen(
                    serviceId = route.serviceId,
                    serviceName = route.serviceName,
                    isResponsible = route.isResponsible
                )
            }
            entry<AttendanceExportRoute> { route ->
                AttendanceExportScreen(
                    preselectedServiceId = route.preselectedServiceId,
                    preselectedServiceName = route.preselectedServiceName
                )
            }
            entry<AttendanceRegisterRoute> { route ->
                AttendanceRegisterScreen(
                    eventId = route.eventId,
                    serviceName = route.serviceName,
                    eventName = route.eventName,
                    isResponsible = route.isResponsible
                )
            }
            entry<AcademicYearSettingsRoute> {
                AcademicYearSettingsScreen()
            }
            entry<AttendanceHistoryRoute> { route ->
                AttendanceHistoryScreen(
                    userId = route.userId,
                    userName = route.userName
                )
            }
            entry<MyAttendanceRoute> {
                MyAttendanceScreen()
            }
            entry<EditSuggestionsRoute> {
                AreaSuggestionsSettingScreen()
            }
            entry<ViewProfileDetailsRoute> { route ->
                ViewProfileDetailsScreen(userId = route.userId)
            }
            entry<DeaconsSchoolLevelsSettingsRoute> {
                DeaconsSchoolLevelsSettingsScreen()
            }
            entry<DeaconsSchoolYearsSettingsRoute> {
                DeaconsSchoolYearsSettingsScreen()
            }
        }
    }
}

