package com.teEcclesia.identity.domain.repository

import com.teEcclesia.identity.domain.model.LoginRequest
import kotlinx.coroutines.flow.StateFlow
import com.teEcclesia.identity.domain.model.AuthenticationTokens

import com.teEcclesia.identity.domain.model.NavigationPermissions
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.identity.domain.model.UserStatus

interface AuthenticationRepository {
    suspend fun login(request: LoginRequest)
    suspend fun reactivateAccount(nationalId: String, password: String)
    suspend fun logout()
    suspend fun refreshAccessToken(): String
    suspend fun refreshRegistrationToken(): String
    suspend fun upgradeRegistrationToken(): String
    fun getAccessToken(): String
    suspend fun getAuthTokens(): AuthenticationTokens?
    suspend fun saveAuthTokens(authTokens: AuthenticationTokens, syncDeviceToken: Boolean = true)
    suspend fun saveRegistrationToken(token: String, refreshToken: String = "", syncDeviceToken: Boolean = true)
    suspend fun isRegistrationPending(): Boolean
    suspend fun clearAuthTokens()
    suspend fun saveUserRole(role: UserRole)
    fun getUserRole(): UserRole?
    suspend fun saveUserStatus(status: UserStatus)
    fun getUserStatus(): UserStatus?
    fun saveCanApproveRequests(canApprove: Boolean)
    fun getCanApproveRequests(): Boolean
    fun getKhademStageId(): Long?
    fun getKhademYearId(): Long?
    fun getResponsibleStageIds(): List<Long>
    fun getResponsibleYearIds(): List<Long>
    fun saveKhademAuthorizationDetails(stageId: Long?, yearId: Long?, responsibleStageIds: List<Long>, responsibleYearIds: List<Long>)
    fun saveExamAuthorizationDetails(canManageExams: Boolean, canManageMaterials: Boolean, canManageAllExamLevels: Boolean, responsibleDeaconsLevelIds: List<Long>)
    fun canManageExams(): Boolean
    fun canManageMaterials(): Boolean
    fun canManageAllExamLevels(): Boolean
    fun getResponsibleDeaconsLevelIds(): List<Long>
    fun saveDeaconsSchoolDetails(isEnrolled: Boolean, hasLevel: Boolean, hasYear: Boolean)
    fun isDeaconsSchoolEnrolled(): Boolean
    suspend fun updateDeviceToken(deviceToken: String)
    fun observeNavigationPermissions(): StateFlow<NavigationPermissions>
}
