package com.teEcclesia.identity.presentation.screen.usersSearch

import com.teEcclesia.identity.domain.model.ProfileResponse
import com.teEcclesia.shared.domain.model.UserRole
import com.teEcclesia.lookups.domain.model.LookupResponse

data class UsersSearchUiState(
    val searchQuery: String = "",
    val selectedRole: UserRole? = null,
    val selectedStage: LookupResponse? = null,
    val selectedYear: LookupResponse? = null,
    val stages: List<LookupResponse> = emptyList(),
    val isStageLoading: Boolean = false,
    val isStageLoadFailed: Boolean = false,
    val years: List<LookupResponse> = emptyList(),
    val roles: List<UserRole> = listOf(UserRole.MAKHDOOM, UserRole.KHADEM, UserRole.PARENT, UserRole.KAHEN),
    val users: List<ProfileResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isPagingLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isFilterSheetVisible: Boolean = false,
    val isStageFilterLocked: Boolean = false,
    val isYearFilterLocked: Boolean = false,
    val hasMorePages: Boolean = true,
    val totalUsersCount: Long = 0L,
    val deaconsSchoolLevelId: Long? = null,
    val deaconsSchoolLevelName: String? = null,
    val deaconsSchoolYearId: Long? = null,
    val deaconsSchoolYearName: String? = null
) {
    val hasActiveFilters: Boolean
        get() = selectedRole != null || selectedStage != null || selectedYear != null || deaconsSchoolLevelId != null || deaconsSchoolYearId != null
}

val ProfileResponse.educationalStageName: String?
    get() = when (role) {
        UserRole.KHADEM -> khademProfile?.educationalStage?.name
        UserRole.MAKHDOOM -> makhdoomProfile?.educationalStage?.name
        else -> null
    }

val ProfileResponse.educationalYearName: String?
    get() = when (role) {
        UserRole.KHADEM -> khademProfile?.educationalYear?.name
        UserRole.MAKHDOOM -> makhdoomProfile?.educationalYear?.name
        else -> null
    }

