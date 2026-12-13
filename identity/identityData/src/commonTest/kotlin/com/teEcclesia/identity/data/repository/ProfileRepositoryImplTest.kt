package com.teEcclesia.identity.data.repository

import com.teEcclesia.identity.domain.model.AuthenticationTokens
import com.teEcclesia.identity.domain.model.CachedProfile
import com.teEcclesia.identity.domain.model.LoginRequest
import com.teEcclesia.identity.domain.model.NavigationPermissions
import com.teEcclesia.identity.domain.model.UserStatus
import com.teEcclesia.identity.domain.repository.AuthenticationRepository
import com.teEcclesia.identity.domain.repository.SettingsRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.identity.domain.util.AppLanguage
import com.teEcclesia.identity.domain.util.AppTheme
import com.teEcclesia.shared.domain.manager.SessionManager
import com.teEcclesia.shared.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileRepositoryImplTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    private fun setupKoin() {
        stopKoin()
        startKoin {
            modules(
                module {
                    single<SessionManager> {
                        object : SessionManager {
                            override suspend fun onSessionExpired(message: String?) {}
                            override suspend fun onUserBlocked(message: String?) {}
                            override suspend fun onForceUpdateRequired(minVersion: String?, message: String?) {}
                        }
                    }
                }
            )
        }
    }

    private fun createMockClient(role: UserRole): HttpClient {
        val jsonBody = """
            {
              "id": "11111111-1111-1111-1111-111111111111",
              "firstName": "Test",
              "secondName": "User",
              "thirdName": "Name",
              "lastName": "Last",
              "displayName": "Test User",
              "fullName": "Test User Name Last",
              "phone": "01000000000",
              "gender": "MALE",
              "status": "APPROVED",
              "role": "${role.name}"
            }
        """.trimIndent()
        val engine = MockEngine {
            respond(
                content = jsonBody,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }

    @Test
    fun `getRegistrationProfile refreshes token when role changes for approved user`() = runTest {
        setupKoin()
        val fakeAuthRepo = FakeAuthenticationRepository(initialRole = UserRole.MAKHDOOM)
        val repository = ProfileRepositoryImpl(
            httpClient = createMockClient(UserRole.KHADEM),
            settingsRepository = FakeSettingsRepository(),
            authorizationService = AuthorizationService(fakeAuthRepo)
        )

        val profile = repository.getRegistrationProfile()

        assertEquals(UserRole.KHADEM, profile.role)
        assertEquals(1, fakeAuthRepo.refreshAccessTokenCalls)
    }

    @Test
    fun `getRegistrationProfile does not refresh token when role is unchanged`() = runTest {
        setupKoin()
        val fakeAuthRepo = FakeAuthenticationRepository(initialRole = UserRole.KHADEM)
        val repository = ProfileRepositoryImpl(
            httpClient = createMockClient(UserRole.KHADEM),
            settingsRepository = FakeSettingsRepository(),
            authorizationService = AuthorizationService(fakeAuthRepo)
        )

        val profile = repository.getRegistrationProfile()

        assertEquals(UserRole.KHADEM, profile.role)
        assertEquals(0, fakeAuthRepo.refreshAccessTokenCalls)
    }

    private class FakeSettingsRepository : SettingsRepository {
        override suspend fun applyLanguage(appLanguage: AppLanguage) {}
        override fun observeAppLanguage(): StateFlow<AppLanguage> = MutableStateFlow(AppLanguage.ENGLISH)
        override fun getCurrentAppLanguage(): AppLanguage = AppLanguage.ENGLISH
        override suspend fun applyAppTheme(appTheme: AppTheme) {}
        override fun observeAppTheme(): StateFlow<AppTheme> = MutableStateFlow(AppTheme.LIGHT)
        override fun getCurrentTheme(): AppTheme = AppTheme.LIGHT
        override suspend fun applyDensityScale(densityScale: Float) {}
        override fun observeDensityScale(): StateFlow<Float> = MutableStateFlow(1f)
        override fun getCurrentDensityScale(): Float = 1f
        override fun observeCachedProfile(): StateFlow<CachedProfile?> = MutableStateFlow(null)
        override fun getCachedProfile(): CachedProfile? = null
        override fun saveCachedProfile(profile: CachedProfile) {}
        override fun clearCachedProfile() {}
    }

    private class FakeAuthenticationRepository(
        initialRole: UserRole?
    ) : AuthenticationRepository {
        private var role: UserRole? = initialRole
        var refreshAccessTokenCalls: Int = 0

        override fun getUserRole(): UserRole? = role
        override suspend fun saveUserRole(role: UserRole) { this.role = role }
        override suspend fun refreshAccessToken(): String {
            refreshAccessTokenCalls++
            return "new-token"
        }

        override suspend fun login(request: LoginRequest) {}
        override suspend fun reactivateAccount(nationalId: String, password: String) {}
        override suspend fun logout() {}
        override suspend fun saveAuthTokens(authTokens: AuthenticationTokens, syncDeviceToken: Boolean) {}
        override suspend fun saveRegistrationToken(token: String, refreshToken: String, syncDeviceToken: Boolean) {}
        override suspend fun getAuthTokens(): AuthenticationTokens? = null
        override fun getAccessToken(): String = ""
        override suspend fun clearAuthTokens() {}
        override suspend fun refreshRegistrationToken(): String = ""
        override suspend fun upgradeRegistrationToken(): String = ""
        override suspend fun isRegistrationPending(): Boolean = false
        override fun getUserStatus(): UserStatus? = UserStatus.APPROVED
        override suspend fun saveUserStatus(status: UserStatus) {}
        override fun getCanApproveRequests(): Boolean = false
        override fun saveCanApproveRequests(canApprove: Boolean) {}
        override fun getKhademStageId(): Long? = null
        override fun getKhademYearId(): Long? = null
        override fun getResponsibleStageIds(): List<Long> = emptyList()
        override fun getResponsibleYearIds(): List<Long> = emptyList()
        override fun saveKhademAuthorizationDetails(stageId: Long?, yearId: Long?, responsibleStageIds: List<Long>, responsibleYearIds: List<Long>) {}
        override fun saveExamAuthorizationDetails(canManageExams: Boolean, canManageMaterials: Boolean, canManageAllExamLevels: Boolean, responsibleDeaconsLevelIds: List<Long>) {}
        override fun canManageExams(): Boolean = false
        override fun canManageMaterials(): Boolean = false
        override fun canManageAllExamLevels(): Boolean = false
        override fun getResponsibleDeaconsLevelIds(): List<Long> = emptyList()
        override fun saveDeaconsSchoolDetails(isEnrolled: Boolean, hasLevel: Boolean, hasYear: Boolean) {}
        override fun isDeaconsSchoolEnrolled(): Boolean = false
        override suspend fun updateDeviceToken(deviceToken: String) {}
        override fun observeNavigationPermissions(): StateFlow<NavigationPermissions> = MutableStateFlow(
            NavigationPermissions(
                isAdmin = false,
                hasRequestsAccess = false,
                hasAttendanceAccess = true,
                canManageExams = false,
                canManageMaterials = false,
                hasReadableMaterialsAccess = false,
                hasStudentExamsAccess = false,
                hasExamsAccess = false,
                hasDeaconsStudyAccess = false
            )
        )
    }
}
