package com.teEcclesia.identity.domain.service

import kotlinx.coroutines.flow.StateFlow
import com.teEcclesia.identity.domain.repository.AuthenticationRepository

import com.teEcclesia.identity.domain.model.NavigationPermissions
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.identity.domain.model.UserStatus

class AuthorizationService(private val authenticationRepository: AuthenticationRepository) {

    fun getAccessToken(): String = authenticationRepository.getAccessToken()

    suspend fun getNewAccessToken(): String {
        return authenticationRepository.refreshAccessToken()
    }

    suspend fun getNewRegistrationToken(): String {
        return authenticationRepository.refreshRegistrationToken()
    }

    suspend fun upgradeRegistrationToken(): String {
        return authenticationRepository.upgradeRegistrationToken()
    }

    suspend fun getRefreshToken(): String {
        return authenticationRepository.getAuthTokens()?.refreshToken ?: ""
    }

    suspend fun clearAuthTokens() {
        authenticationRepository.clearAuthTokens()
    }

    suspend fun isRegistrationPending(): Boolean {
        return authenticationRepository.isRegistrationPending()
    }

    fun getUserRole(): UserRole? = authenticationRepository.getUserRole()

    suspend fun saveUserRole(role: UserRole) = authenticationRepository.saveUserRole(role)

    fun getUserStatus(): UserStatus? = authenticationRepository.getUserStatus()

    suspend fun saveUserStatus(status: UserStatus) = authenticationRepository.saveUserStatus(status)

    fun canApproveRequests(): Boolean = authenticationRepository.getCanApproveRequests()
    
    fun saveCanApproveRequests(canApprove: Boolean) = authenticationRepository.saveCanApproveRequests(canApprove)

    fun getKhademStageId(): Long? = authenticationRepository.getKhademStageId()

    fun getKhademYearId(): Long? = authenticationRepository.getKhademYearId()

    fun getResponsibleStageIds(): List<Long> = authenticationRepository.getResponsibleStageIds()

    fun getResponsibleYearIds(): List<Long> = authenticationRepository.getResponsibleYearIds()

    fun saveKhademAuthorizationDetails(
        stageId: Long?,
        yearId: Long?,
        responsibleStageIds: List<Long>,
        responsibleYearIds: List<Long>
    ) {
        authenticationRepository.saveKhademAuthorizationDetails(stageId, yearId, responsibleStageIds, responsibleYearIds)
    }

    fun saveExamAuthorizationDetails(
        canManageExams: Boolean,
        canManageMaterials: Boolean,
        canManageAllExamLevels: Boolean,
        responsibleDeaconsLevelIds: List<Long>
    ) {
        authenticationRepository.saveExamAuthorizationDetails(
            canManageExams = canManageExams,
            canManageMaterials = canManageMaterials,
            canManageAllExamLevels = canManageAllExamLevels,
            responsibleDeaconsLevelIds = responsibleDeaconsLevelIds
        )
    }

    fun canManageExams(): Boolean {
        val role = getUserRole()
        return role == UserRole.ADMIN || (role == UserRole.KHADEM && authenticationRepository.canManageExams())
    }

    fun canManageMaterials(): Boolean {
        val role = getUserRole()
        return role == UserRole.ADMIN || (role == UserRole.KHADEM && authenticationRepository.canManageMaterials())
    }

    fun hasReadableMaterialsAccess(): Boolean {
        return authenticationRepository.observeNavigationPermissions().value.hasReadableMaterialsAccess
    }

    fun canManageAllExamLevels(): Boolean =
        getUserRole() == UserRole.ADMIN || authenticationRepository.canManageAllExamLevels()

    fun getResponsibleDeaconsLevelIds(): List<Long> =
        authenticationRepository.getResponsibleDeaconsLevelIds()

    fun saveDeaconsSchoolDetails(isEnrolled: Boolean, hasLevel: Boolean, hasYear: Boolean) {
        authenticationRepository.saveDeaconsSchoolDetails(isEnrolled, hasLevel, hasYear)
    }

    fun isDeaconsSchoolEnrolled(): Boolean = authenticationRepository.isDeaconsSchoolEnrolled()

    fun canSearchUsers(): Boolean {
        val role = getUserRole()
        if (role == UserRole.ADMIN) return true
        if (role == UserRole.KHADEM) {
            return getKhademStageId() != null || getKhademYearId() != null
        }
        return false
    }

    fun canAddStudent(): Boolean {
        val role = getUserRole()
        if (role == UserRole.ADMIN) return true
        if (role == UserRole.KHADEM) {
            return getResponsibleStageIds().isNotEmpty() || getResponsibleYearIds().isNotEmpty()
        }
        return false
    }

    fun hasRegistrationRequestsAccess(): Boolean {
        val role = getUserRole()
        return role == UserRole.ADMIN || (role == UserRole.KHADEM && canApproveRequests())
    }

    fun hasAttendanceAccess(): Boolean {
        val role = getUserRole()
        return role == UserRole.ADMIN || role == UserRole.KHADEM
    }

    fun isAdmin(): Boolean = getUserRole() == UserRole.ADMIN

    fun observeNavigationPermissions(): StateFlow<NavigationPermissions> = authenticationRepository.observeNavigationPermissions()
}
