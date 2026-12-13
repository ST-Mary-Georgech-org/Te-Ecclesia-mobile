package com.teEcclesia.identity.presentation.screen.attendance.export

import androidx.navigation3.runtime.NavKey
import com.teEcclesia.designsystem.navigation.DispatcherProvider
import com.teEcclesia.designsystem.navigation.ResultStore
import com.teEcclesia.designsystem.navigation.SnackBarManager
import com.teEcclesia.designsystem.navigation.effector.Effect
import com.teEcclesia.designsystem.navigation.effector.Effector
import com.teEcclesia.identity.domain.model.AuthenticationTokens
import com.teEcclesia.identity.domain.model.LoginRequest
import com.teEcclesia.identity.domain.model.NavigationPermissions
import com.teEcclesia.identity.domain.model.UserStatus
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportAudience
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportParam
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportScope
import com.teEcclesia.identity.domain.model.attendance.AttendeeUserPreview
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.EventAttendee
import com.teEcclesia.identity.domain.model.attendance.ServiceEvent
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.identity.domain.model.attendance.ServiceRepeatedEventRequest
import com.teEcclesia.identity.domain.model.attendance.UserAttendanceHistory
import com.teEcclesia.identity.domain.repository.AttendanceRepository
import com.teEcclesia.identity.domain.repository.AuthenticationRepository
import com.teEcclesia.identity.domain.service.AuthorizationService
import com.teEcclesia.lookups.domain.model.AreaResponse
import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AttendanceExportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private fun setupKoin() {
        stopKoin()
        Dispatchers.setMain(testDispatcher)
        startKoin {
            modules(
                module {
                    single<Effector> { FakeEffector() }
                    single { SnackBarManager() }
                    single { ResultStore() }
                    single<DispatcherProvider> {
                        object : DispatcherProvider {
                            override val main: CoroutineDispatcher = testDispatcher
                            override val io: CoroutineDispatcher = testDispatcher
                            override val default: CoroutineDispatcher = testDispatcher
                        }
                    }
                }
            )
        }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `scope switching, stage-year pruning, date validation and export param`() = runTest(testDispatcher) {
        setupKoin()
        val year1 = LookupResponse(id = 101L, name = "Grade 1", subItems = emptyList())
        val stage1 = LookupResponse(id = 1L, name = "Primary", subItems = listOf(year1))
        val service1 = ChurchService(
            id = 5L,
            name = "Primary Meeting",
            createdAt = LocalDateTime(2026, 1, 1, 10, 0),
            isResponsible = true,
            educationalStages = listOf(stage1),
            responsibleServants = emptyList(),
            repeatedEvent = null
        )
        val fakeAttendanceRepo = FakeAttendanceRepository(services = listOf(service1))
        val fakeLookupRepo = FakeLookupRepository(stages = listOf(stage1))
        var savedFileName: String? = null
        var savedBytes: ByteArray? = null

        val viewModel = AttendanceExportViewModel(
            preselectedServiceId = null,
            preselectedServiceName = null,
            attendanceRepository = fakeAttendanceRepo,
            lookupRepository = fakeLookupRepo,
            authorizationService = AuthorizationService(FakeAuthenticationRepository(UserRole.ADMIN)),
            saveExcel = { name, bytes ->
                savedFileName = name
                savedBytes = bytes
                true
            }
        )
        advanceUntilIdle()

        assertFalse(viewModel.state.value.canExport)

        viewModel.onSelectService(service1)
        assertTrue(viewModel.state.value.canExport)

        viewModel.onOpenDatePicker(ExportDatePickerTarget.FROM_DATE)
        viewModel.onDateSelected(LocalDate(2026, 5, 10))
        viewModel.onOpenDatePicker(ExportDatePickerTarget.TO_DATE)
        viewModel.onDateSelected(LocalDate(2026, 5, 1))
        assertTrue(viewModel.state.value.hasInvalidDateRange)
        assertFalse(viewModel.state.value.canExport)

        viewModel.onOpenDatePicker(ExportDatePickerTarget.TO_DATE)
        viewModel.onDateSelected(LocalDate(2026, 5, 20))
        assertFalse(viewModel.state.value.hasInvalidDateRange)
        assertTrue(viewModel.state.value.canExport)

        viewModel.onToggleStage(stage1)
        viewModel.onToggleYear(year1)
        assertEquals(listOf(year1), viewModel.state.value.availableYears)
        assertEquals(listOf(year1), viewModel.state.value.selectedYears)

        viewModel.onToggleStage(stage1)
        assertEquals(emptyList(), viewModel.state.value.selectedYears)

        viewModel.onToggleStage(stage1)
        viewModel.onToggleYear(year1)
        viewModel.onSelectAudience(AttendanceExportAudience.ATTENDEES_ONLY)
        viewModel.onToggleRole(UserRole.MAKHDOOM)

        viewModel.onClickExport()
        advanceUntilIdle()

        val exportedParam = assertNotNull(fakeAttendanceRepo.lastExportParam)
        assertEquals(AttendanceExportScope.FULL_SERVICE, exportedParam.scope)
        assertEquals(5L, exportedParam.serviceId)
        assertEquals(LocalDate(2026, 5, 10), exportedParam.fromDate)
        assertEquals(LocalDate(2026, 5, 20), exportedParam.toDate)
        assertEquals(AttendanceExportAudience.ATTENDEES_ONLY, exportedParam.audience)
        assertEquals(listOf(UserRole.MAKHDOOM), exportedParam.roles)
        assertEquals(listOf(1L), exportedParam.educationalStageIds)
        assertEquals(listOf(101L), exportedParam.educationalYearIds)
        assertEquals("Primary_Meeting_attendance", savedFileName)
        assertNotNull(savedBytes)

        viewModel.onSelectScope(AttendanceExportScope.SELECTED_EVENTS)
        assertFalse(viewModel.state.value.canExport)
    }

    private class FakeEffector : Effector {
        override val effect: Flow<Effect> = emptyFlow()
        override suspend fun navigate(route: NavKey, forceNavigate: Boolean) {}
        override suspend fun popBackStack() {}
        override suspend fun resetTo(route: NavKey, forceNavigate: Boolean) {}
        override suspend fun resetTo(routes: List<NavKey>, forceNavigate: Boolean) {}
    }

    private class FakeLookupRepository(
        private val stages: List<LookupResponse>
    ) : LookupRepository {
        override suspend fun getEducationalStages(pageQuery: PageQuery, forRole: UserRole?): PagedData<LookupResponse> {
            return PagedData(data = stages, totalItems = stages.size.toLong(), isLastPage = true)
        }
        override suspend fun getRanks(pageQuery: PageQuery) = PagedData<LookupResponse>(emptyList(), 0, true)
        override suspend fun getAreas(query: String?, pageQuery: PageQuery) = PagedData<String>(emptyList(), 0, true)
        override suspend fun getAreasForSuggestions(query: String?, pageQuery: PageQuery) = PagedData<AreaResponse>(emptyList(), 0, true)
        override suspend fun createArea(area: AreaResponse) = LookupResponse(0L, area.name, emptyList())
        override suspend fun updateArea(area: AreaResponse) = LookupResponse(area.id, area.name, emptyList())
        override suspend fun deleteArea(id: Long) {}
        override suspend fun getDeaconsSchoolLevels(query: String?, pageQuery: PageQuery) = PagedData<LookupResponse>(emptyList(), 0, true)
        override suspend fun createDeaconsSchoolLevel(name: String) = LookupResponse(0L, name, emptyList())
        override suspend fun updateDeaconsSchoolLevel(id: Long, name: String) = LookupResponse(id, name, emptyList())
        override suspend fun deleteDeaconsSchoolLevel(id: Long) {}
        override suspend fun getDeaconsSchoolYears(query: String?, pageQuery: PageQuery) = PagedData<LookupResponse>(emptyList(), 0, true)
        override suspend fun createDeaconsSchoolYear(name: String) = LookupResponse(0L, name, emptyList())
        override suspend fun updateDeaconsSchoolYear(id: Long, name: String) = LookupResponse(id, name, emptyList())
        override suspend fun deleteDeaconsSchoolYear(id: Long) {}
    }

    private class FakeAttendanceRepository(
        private val services: List<ChurchService>
    ) : AttendanceRepository {
        var lastExportParam: AttendanceExportParam? = null

        override suspend fun getServices(page: Int, size: Int): PagedData<ChurchService> {
            return PagedData(data = services, totalItems = services.size.toLong(), isLastPage = true)
        }

        override suspend fun exportAttendanceExcel(param: AttendanceExportParam): ByteArray {
            lastExportParam = param
            return byteArrayOf(1, 2, 3)
        }

        override suspend fun createService(name: String, educationalStageIds: List<Long>, responsibleServantIds: List<String>, repeatedEvent: ServiceRepeatedEventRequest?) = services.first()
        override suspend fun updateService(id: Long, name: String, educationalStageIds: List<Long>, responsibleServantIds: List<String>, repeatedEvent: ServiceRepeatedEventRequest?) = services.first()
        override suspend fun deleteService(id: Long) {}
        override suspend fun getEvents(serviceId: Long, page: Int, size: Int) = PagedData<ServiceEvent>(emptyList(), 0, true)
        override suspend fun searchEvents(query: String?, serviceId: Long?, fromDate: LocalDate?, toDate: LocalDate?, managedOnly: Boolean, pageQuery: PageQuery) = PagedData<ServiceEventSearchItem>(emptyList(), 0, true)
        override suspend fun createEvent(serviceId: Long, name: String?, date: LocalDate, startTime: LocalTime, endTime: LocalTime) = throw UnsupportedOperationException()
        override suspend fun createRepeatedEvent(serviceId: Long, name: String?, startDate: LocalDate, startTime: LocalTime, endTime: LocalTime, repeatEvery: Int) = throw UnsupportedOperationException()
        override suspend fun updateEvent(eventId: Long, name: String?, date: LocalDate, startTime: LocalTime, endTime: LocalTime) = throw UnsupportedOperationException()
        override suspend fun deleteEvent(eventId: Long) {}
        override suspend fun getAttendees(eventId: Long, page: Int, size: Int) = PagedData<EventAttendee>(emptyList(), 0, true)
        override suspend fun getUserByCode(code: String) = throw UnsupportedOperationException()
        override suspend fun searchUsers(query: String) = emptyList<AttendeeUserPreview>()
        override suspend fun searchServants(query: String) = emptyList<AttendeeUserPreview>()
        override suspend fun addAttendee(eventId: Long, code: String) = throw UnsupportedOperationException()
        override suspend fun removeAttendee(eventId: Long, userId: String) {}
        override suspend fun getUserAttendanceHistory(userId: String, serviceId: Long?, page: Int, size: Int) = PagedData<UserAttendanceHistory>(emptyList(), 0, true)
        override suspend fun getMyAttendanceHistory(serviceId: Long?, page: Int, size: Int) = PagedData<UserAttendanceHistory>(emptyList(), 0, true)
    }

    private class FakeAuthenticationRepository(
        private var role: UserRole?
    ) : AuthenticationRepository {
        override fun getUserRole(): UserRole? = role
        override suspend fun login(request: LoginRequest) {}
        override suspend fun reactivateAccount(nationalId: String, password: String) {}
        override suspend fun logout() {}
        override suspend fun saveAuthTokens(authTokens: AuthenticationTokens, syncDeviceToken: Boolean) {}
        override suspend fun saveRegistrationToken(token: String, refreshToken: String, syncDeviceToken: Boolean) {}
        override suspend fun getAuthTokens(): AuthenticationTokens? = null
        override fun getAccessToken(): String = ""
        override suspend fun clearAuthTokens() {}
        override suspend fun refreshAccessToken(): String = ""
        override suspend fun refreshRegistrationToken(): String = ""
        override suspend fun upgradeRegistrationToken(): String = ""
        override suspend fun isRegistrationPending(): Boolean = false
        override suspend fun saveUserRole(role: UserRole) { this.role = role }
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
                isAdmin = role == UserRole.ADMIN,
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
