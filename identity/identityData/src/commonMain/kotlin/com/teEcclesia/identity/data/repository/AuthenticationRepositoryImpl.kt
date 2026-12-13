package com.teEcclesia.identity.data.repository

import com.russhwolf.settings.Settings
import com.teEcclesia.identity.data.dataSource.local.setting.accessToken
import com.teEcclesia.identity.data.dataSource.local.setting.canApproveRequests
import com.teEcclesia.identity.data.dataSource.local.setting.canManageAllExamLevels
import com.teEcclesia.identity.data.dataSource.local.setting.canManageExams
import com.teEcclesia.identity.data.dataSource.local.setting.canManageMaterials
import com.teEcclesia.identity.data.dataSource.local.setting.hasDeaconsSchoolLevel
import com.teEcclesia.identity.data.dataSource.local.setting.hasDeaconsSchoolYear
import com.teEcclesia.identity.data.dataSource.local.setting.isDeaconsSchoolEnrolled
import com.teEcclesia.identity.data.dataSource.local.setting.khademStageId
import com.teEcclesia.identity.data.dataSource.local.setting.khademYearId
import com.teEcclesia.identity.data.dataSource.local.setting.refreshToken
import com.teEcclesia.identity.data.dataSource.local.setting.responsibleDeaconsLevelIds
import com.teEcclesia.identity.data.dataSource.local.setting.responsibleStageIds
import com.teEcclesia.identity.data.dataSource.local.setting.responsibleYearIds
import com.teEcclesia.identity.data.dataSource.local.setting.userRole
import com.teEcclesia.identity.data.dataSource.local.setting.userStatus
import com.teEcclesia.identity.data.dataSource.remote.dto.auth.request.ReactivateAccountRequestDto
import com.teEcclesia.identity.data.dataSource.remote.dto.auth.request.RefreshRequestDto
import com.teEcclesia.identity.data.dataSource.remote.dto.auth.request.UpdateDeviceTokenRequestDto
import com.teEcclesia.identity.data.dataSource.remote.dto.auth.request.toDto
import com.teEcclesia.identity.data.dataSource.remote.dto.auth.response.AuthenticationResponse
import com.teEcclesia.identity.data.dataSource.remote.dto.auth.response.toDomain
import com.teEcclesia.identity.data.utils.invalidateAuthTokens
import com.teEcclesia.identity.domain.model.AuthenticationTokens
import com.teEcclesia.identity.domain.model.LoginRequest
import com.teEcclesia.identity.domain.model.NavigationPermissions
import com.teEcclesia.identity.domain.model.UserStatus
import com.teEcclesia.identity.domain.repository.AuthenticationRepository
import com.teEcclesia.identity.domain.repository.SettingsRepository
import com.teEcclesia.shared.data.shared.BaseRepository
import com.teEcclesia.shared.domain.exception.UnAuthorizedException
import com.teEcclesia.shared.domain.exception.UserIsBlockedException
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.push.PushTokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class AuthenticationRepositoryImpl(
    client: HttpClient,
    private val settings: Settings,
    private val settingsRepository: SettingsRepository,
    private val pushTokenProvider: PushTokenProvider,
) : BaseRepository(client), AuthenticationRepository {

    private val observableNavigationPermissions: MutableStateFlow<NavigationPermissions> =
        MutableStateFlow(calculateNavigationPermissions())

    private fun calculateNavigationPermissions(): NavigationPermissions {
        val roleStr = settings.userRole
        val role =
            if (roleStr.isBlank()) null else runCatching { UserRole.valueOf(roleStr) }.getOrNull()
        val canApprove = settings.canApproveRequests
        val canManageExams = role == UserRole.ADMIN || (role == UserRole.KHADEM && settings.canManageExams)
        val canManageMaterials = role == UserRole.ADMIN || (role == UserRole.KHADEM && settings.canManageMaterials)
        val responsibleLevels = getResponsibleDeaconsLevelIds()
        val hasStudentExamsAccess = settings.isDeaconsSchoolEnrolled && settings.hasDeaconsSchoolLevel && settings.hasDeaconsSchoolYear
        val hasReadableMaterialsAccess = role == UserRole.ADMIN ||
            hasStudentExamsAccess ||
            canManageMaterials ||
            (role == UserRole.KHADEM && (settings.canManageAllExamLevels || responsibleLevels.isNotEmpty()))
        val hasExamsAccess = canManageExams || hasStudentExamsAccess
        val hasDeaconsStudyAccess = hasExamsAccess || hasReadableMaterialsAccess
        return NavigationPermissions(
            isAdmin = role == UserRole.ADMIN,
            hasRequestsAccess = role == UserRole.ADMIN || (role == UserRole.KHADEM && canApprove),
            hasAttendanceAccess = role == UserRole.ADMIN || role == UserRole.KHADEM,
            canManageExams = canManageExams,
            canManageMaterials = canManageMaterials,
            hasReadableMaterialsAccess = hasReadableMaterialsAccess,
            hasStudentExamsAccess = hasStudentExamsAccess,
            hasExamsAccess = hasExamsAccess,
            hasDeaconsStudyAccess = hasDeaconsStudyAccess
        )
    }

    private fun updateRequestsAccess() {
        observableNavigationPermissions.value = calculateNavigationPermissions()
    }

    override suspend fun login(request: LoginRequest) {
        val deviceToken = pushTokenProvider.getToken().orEmpty()
        val response = tryToExecute<AuthenticationResponse> {
            post(LOGIN_ENDPOINT) {
                setBody(request.toDto(deviceToken))
            }
        }

        settingsRepository.clearCachedProfile()
        saveTokens(response.toDomain(), syncDeviceToken = false)
        client.invalidateAuthTokens()
    }

    override suspend fun reactivateAccount(nationalId: String, password: String) {
        val deviceToken = pushTokenProvider.getToken().orEmpty()
        val response = tryToExecute<AuthenticationResponse> {
            post(REACTIVATE_ENDPOINT) {
                setBody(
                    ReactivateAccountRequestDto(
                        nationalId = nationalId,
                        password = password,
                        deviceToken = deviceToken.ifEmpty { null }
                    )
                )
            }
        }

        settingsRepository.clearCachedProfile()
        saveTokens(response.toDomain(), syncDeviceToken = false)
        client.invalidateAuthTokens()
    }

    override suspend fun logout() {
        val deviceToken = pushTokenProvider.getToken().orEmpty()
        withContext(NonCancellable) {
            tryToExecute<Unit>(
                finally = {
                    clearAuthState()
                }
            ) {
                post(LOGOUT_ENDPOINT) {
                    setBody(RefreshRequestDto(settings.refreshToken, deviceToken))
                }
            }
        }
    }

    private val refreshMutex = Mutex()

    override suspend fun refreshAccessToken(): String {
        val tokenBeforeLock = settings.accessToken
        return refreshMutex.withLock {
            if (settings.accessToken.isNotBlank() && settings.accessToken != tokenBeforeLock) {
                return@withLock settings.accessToken
            }
            withContext(NonCancellable) {
                try {
                    val currentRefreshToken = settings.refreshToken
                    if (currentRefreshToken.isBlank()) {
                        throw UnAuthorizedException(null)
                    }
                    val deviceToken = pushTokenProvider.getToken().orEmpty()
                    val response = tryToExecute<AuthenticationResponse> {
                        post(REFRESH_ENDPOINT) {
                            setBody(RefreshRequestDto(currentRefreshToken, deviceToken))
                        }
                    }
                    saveTokens(response.toDomain(), syncDeviceToken = false)
                    settings.accessToken
                } catch (e: UnAuthorizedException) {
                    clearAuthState()
                    sessionManager.onSessionExpired()
                    throw e
                } catch (e: UserIsBlockedException) {
                    clearAuthState()
                    sessionManager.onUserBlocked()
                    throw e
                }
            }
        }
    }

    private suspend fun clearAuthState() {
        client.invalidateAuthTokens()
        clearAuthTokens()
        lastSyncedDeviceToken = null
        pushTokenProvider.deleteToken()
    }


    override suspend fun refreshRegistrationToken(): String {
        val tokenBeforeLock = settings.accessToken
        return refreshMutex.withLock {
            if (settings.accessToken.isNotBlank() && settings.accessToken != tokenBeforeLock) {
                return@withLock settings.accessToken
            }
            withContext(NonCancellable) {
                try {
                    val currentRefreshToken = settings.refreshToken
                    if (currentRefreshToken.isBlank()) {
                        throw UnAuthorizedException(null)
                    }
                    val deviceToken = pushTokenProvider.getToken().orEmpty()
                    val response = tryToExecute<AuthenticationResponse> {
                        post(REFRESH_REGISTRATION_ENDPOINT) {
                            setBody(RefreshRequestDto(currentRefreshToken, deviceToken))
                        }
                    }
                    saveRegistrationToken(response.accessToken, response.refreshToken, syncDeviceToken = false)
                    response.accessToken
                } catch (e: UnAuthorizedException) {
                    clearAuthState()
                    sessionManager.onSessionExpired()
                    throw e
                } catch (e: UserIsBlockedException) {
                    clearAuthState()
                    sessionManager.onUserBlocked()
                    throw e
                }
            }
        }
    }

    override suspend fun upgradeRegistrationToken(): String {
        return withContext(NonCancellable) {
            val response = tryToExecute<AuthenticationResponse> {
                post(UPGRADE_REGISTRATION_TOKEN_ENDPOINT)
            }
            saveTokens(response.toDomain(), syncDeviceToken = true)
            client.invalidateAuthTokens()
            settings.accessToken
        }
    }

    override fun getAccessToken(): String = settings.accessToken

    override suspend fun getAuthTokens(): AuthenticationTokens? =
        createAuthTokensIfValid(settings.accessToken, settings.refreshToken)

    private fun createAuthTokensIfValid(
        accessToken: String,
        refreshToken: String
    ): AuthenticationTokens? =
        AuthenticationTokens(accessToken, refreshToken).takeIf {
            accessToken.isNotBlank() && refreshToken.isNotBlank()
        }

    override suspend fun clearAuthTokens() {
        saveTokensToSettings(AuthenticationTokens(accessToken = "", refreshToken = ""))
        settings.userRole = ""
        settings.userStatus = ""
        settings.canApproveRequests = false
        settings.khademStageId = -1L
        settings.khademYearId = -1L
        settings.responsibleStageIds = ""
        settings.responsibleYearIds = ""
        settings.isDeaconsSchoolEnrolled = false
        settings.hasDeaconsSchoolLevel = false
        settings.hasDeaconsSchoolYear = false
        settings.canManageExams = false
        settings.canManageMaterials = false
        settings.canManageAllExamLevels = false
        settings.responsibleDeaconsLevelIds = ""
        settingsRepository.clearCachedProfile()
        updateRequestsAccess()
    }

    override suspend fun saveUserRole(role: UserRole) {
        if (settings.userRole != role.name) {
            settings.userRole = role.name
            updateRequestsAccess()
        }
    }

    override fun getUserRole(): UserRole? {
        val roleStr = settings.userRole
        if (roleStr.isBlank()) return null
        return try {
            UserRole.valueOf(roleStr)
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun saveUserStatus(status: UserStatus) {
        if (settings.userStatus != status.name) {
            settings.userStatus = status.name
        }
    }

    override fun getUserStatus(): UserStatus? {
        val statusStr = settings.userStatus
        if (statusStr.isBlank()) return null
        return runCatching { UserStatus.valueOf(statusStr) }.getOrNull()
    }

    override fun saveCanApproveRequests(canApprove: Boolean) {
        if (settings.canApproveRequests != canApprove) {
            settings.canApproveRequests = canApprove
            updateRequestsAccess()
        }
    }

    override fun getKhademStageId(): Long? {
        val id = settings.khademStageId
        return if (id == -1L) null else id
    }

    override fun getKhademYearId(): Long? {
        val id = settings.khademYearId
        return if (id == -1L) null else id
    }

    override fun getResponsibleStageIds(): List<Long> {
        val str = settings.responsibleStageIds
        if (str.isBlank()) return emptyList()
        return str.split(",").mapNotNull { it.trim().toLongOrNull() }
    }

    override fun getResponsibleYearIds(): List<Long> {
        val str = settings.responsibleYearIds
        if (str.isBlank()) return emptyList()
        return str.split(",").mapNotNull { it.trim().toLongOrNull() }
    }

    override fun saveKhademAuthorizationDetails(
        stageId: Long?,
        yearId: Long?,
        responsibleStageIds: List<Long>,
        responsibleYearIds: List<Long>
    ) {
        settings.khademStageId = stageId ?: -1L
        settings.khademYearId = yearId ?: -1L
        settings.responsibleStageIds = responsibleStageIds.joinToString(",")
        settings.responsibleYearIds = responsibleYearIds.joinToString(",")
    }

    override fun saveExamAuthorizationDetails(
        canManageExams: Boolean,
        canManageMaterials: Boolean,
        canManageAllExamLevels: Boolean,
        responsibleDeaconsLevelIds: List<Long>
    ) {
        settings.canManageExams = canManageExams
        settings.canManageMaterials = canManageMaterials
        settings.canManageAllExamLevels = canManageAllExamLevels
        settings.responsibleDeaconsLevelIds = responsibleDeaconsLevelIds.joinToString(",")
        updateRequestsAccess()
    }

    override fun canManageExams(): Boolean = settings.canManageExams

    override fun canManageMaterials(): Boolean = settings.canManageMaterials

    override fun canManageAllExamLevels(): Boolean = settings.canManageAllExamLevels

    override fun getResponsibleDeaconsLevelIds(): List<Long> {
        val str = settings.responsibleDeaconsLevelIds
        if (str.isBlank()) return emptyList()
        return str.split(",").mapNotNull { it.trim().toLongOrNull() }
    }

    override fun getCanApproveRequests(): Boolean {
        return settings.canApproveRequests
    }

    override suspend fun saveRegistrationToken(token: String, refreshToken: String, syncDeviceToken: Boolean) {
        settings.accessToken = token
        if (refreshToken.isNotBlank()) {
            settings.refreshToken = refreshToken
        }
        settings.userStatus = UserStatus.PROFILE_INCOMPLETE.name
        client.invalidateAuthTokens()
        if (syncDeviceToken && token.isNotBlank() && refreshToken.isNotBlank()) {
            syncDeviceTokenIfAvailable()
        }
    }

    override suspend fun isRegistrationPending(): Boolean {
        val status = getUserStatus()
        return status == UserStatus.PROFILE_INCOMPLETE ||
                status == UserStatus.UNVERIFIED ||
                status == UserStatus.PENDING_APPROVAL
    }

    private val deviceTokenMutex = Mutex()
    private var lastSyncedDeviceToken: String? = null

    override suspend fun updateDeviceToken(deviceToken: String) {
        if (deviceToken.isBlank()) return
        deviceTokenMutex.withLock {
            if (deviceToken == lastSyncedDeviceToken) return
            val refreshToken = settings.refreshToken
            if (refreshToken.isNotBlank()) {
                try {
                    tryToExecute<Unit> {
                        patch(DEVICE_TOKEN_ENDPOINT) {
                            setBody(
                                UpdateDeviceTokenRequestDto(
                                    refreshToken = refreshToken,
                                    deviceToken = deviceToken
                                )
                            )
                        }
                    }
                    lastSyncedDeviceToken = deviceToken
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }
        }
    }



    override fun saveDeaconsSchoolDetails(isEnrolled: Boolean, hasLevel: Boolean, hasYear: Boolean) {
        settings.isDeaconsSchoolEnrolled = isEnrolled
        settings.hasDeaconsSchoolLevel = hasLevel
        settings.hasDeaconsSchoolYear = hasYear
        updateRequestsAccess()
    }

    override fun isDeaconsSchoolEnrolled(): Boolean = settings.isDeaconsSchoolEnrolled

    override fun observeNavigationPermissions(): StateFlow<NavigationPermissions> = observableNavigationPermissions

    override suspend fun saveAuthTokens(authTokens: AuthenticationTokens, syncDeviceToken: Boolean) {
        saveTokens(authTokens, syncDeviceToken = syncDeviceToken)
    }

    private suspend fun saveTokens(authTokens: AuthenticationTokens, syncDeviceToken: Boolean = true) {
        saveTokensToSettings(authTokens)
        if (syncDeviceToken && authTokens.accessToken.isNotBlank() && authTokens.refreshToken.isNotBlank()) {
            syncDeviceTokenIfAvailable()
        }
    }

    private suspend fun syncDeviceTokenIfAvailable() {
        val deviceToken = pushTokenProvider.getToken()
        if (!deviceToken.isNullOrBlank()) {
            updateDeviceToken(deviceToken)
        }
    }

    private fun saveTokensToSettings(authTokens: AuthenticationTokens) {
        settings.accessToken = authTokens.accessToken
        settings.refreshToken = authTokens.refreshToken
    }

    companion object {
        const val LOGIN_ENDPOINT = "api/v1/identity/auth/login"
        const val REACTIVATE_ENDPOINT = "api/v1/identity/auth/reactivate"
        const val REFRESH_ENDPOINT = "api/v1/identity/auth/refresh"
        const val REFRESH_REGISTRATION_ENDPOINT = "api/v1/identity/auth/refresh-registration"
        const val UPGRADE_REGISTRATION_TOKEN_ENDPOINT = "api/v1/identity/auth/upgrade-registration-token"
        const val LOGOUT_ENDPOINT = "api/v1/identity/auth/logout"
        const val DEVICE_TOKEN_ENDPOINT = "api/v1/identity/auth/device-token"
    }
}
