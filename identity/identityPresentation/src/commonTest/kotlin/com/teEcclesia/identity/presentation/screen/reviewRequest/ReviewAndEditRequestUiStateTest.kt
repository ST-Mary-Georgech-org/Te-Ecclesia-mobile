package com.teEcclesia.identity.presentation.screen.reviewRequest

import com.teEcclesia.lookups.domain.model.LookupResponse
import com.teEcclesia.shared.domain.model.UserRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ReviewAndEditRequestUiStateTest {

    @Test
    fun `toRegisterRequest populates adminKhademProfile only when admin edits khadem`() {
        val level1 = LookupResponse(id = 10L, name = "Level 1", subItems = emptyList())
        val level2 = LookupResponse(id = 20L, name = "Level 2", subItems = emptyList())
        val state = ReviewAndEditRequestUiState(
            isAdmin = true,
            selectedRole = UserRole.KHADEM,
            canManageExams = true,
            canManageAllExamLevels = false,
            responsibleDeaconsSchoolLevels = listOf(level1, level2)
        )

        val request = state.toRegisterRequest()

        assertNotNull(request.khademProfile)
        val adminKhademProfile = assertNotNull(request.adminKhademProfile)
        assertEquals(true, adminKhademProfile.canManageExams)
        assertEquals(false, adminKhademProfile.canManageAllExamLevels)
        assertEquals(listOf(10L, 20L), adminKhademProfile.responsibleDeaconsSchoolLevelIds)
    }

    @Test
    fun `toRegisterRequest sets adminKhademProfile null when non-admin or non-khadem`() {
        val nonAdminState = ReviewAndEditRequestUiState(
            isAdmin = false,
            selectedRole = UserRole.KHADEM,
            canManageExams = true
        )
        assertNull(nonAdminState.toRegisterRequest().adminKhademProfile)

        val makhdoomState = ReviewAndEditRequestUiState(
            isAdmin = true,
            selectedRole = UserRole.MAKHDOOM,
            canManageExams = true
        )
        assertNull(makhdoomState.toRegisterRequest().adminKhademProfile)
    }

    @Test
    fun `toRegisterRequest clears level ids when canManageAllExamLevels or canManageExams disabled`() {
        val level = LookupResponse(id = 10L, name = "Level 1", subItems = emptyList())
        val allLevelsState = ReviewAndEditRequestUiState(
            isAdmin = true,
            selectedRole = UserRole.KHADEM,
            canManageExams = true,
            canManageAllExamLevels = true,
            responsibleDeaconsSchoolLevels = listOf(level)
        )
        assertEquals(
            emptyList(),
            allLevelsState.toRegisterRequest().adminKhademProfile?.responsibleDeaconsSchoolLevelIds
        )

        val disabledState = ReviewAndEditRequestUiState(
            isAdmin = true,
            selectedRole = UserRole.KHADEM,
            canManageExams = false,
            canManageAllExamLevels = false,
            responsibleDeaconsSchoolLevels = listOf(level)
        )
        val disabledAdminProfile = assertNotNull(disabledState.toRegisterRequest().adminKhademProfile)
        assertEquals(false, disabledAdminProfile.canManageExams)
        assertEquals(emptyList(), disabledAdminProfile.responsibleDeaconsSchoolLevelIds)
    }
}
