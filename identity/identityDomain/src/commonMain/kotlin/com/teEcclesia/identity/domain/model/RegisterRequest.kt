package com.teEcclesia.identity.domain.model

import com.teEcclesia.shared.domain.model.UserRole

data class RegisterRequest(
    val firstName: String,
    val secondName: String,
    val thirdName: String,
    val lastName: String,
    val displayName: String,
    val nationalId: String,
    val phone: String,
    val homePhone: String,
    val email: String?,
    val password: String? = null,
    val imageUrl: String? = null,
    val identityDocumentImageUrl: String? = null,
    val job: String?,
    val buildingNo: String,
    val street: String,
    val streetBranch: String?,
    val area: String,
    val floor: String,
    val apartment: String?,
    val specialMark: String,
    val role: UserRole?,
    val confessionPriestId: String?,
    val externalConfessionPriestName: String?,
    val externalConfessionChurch: String?,
    val externalConfessionPhone: String?,
    val ordinationProfile: OrdinationProfileRequest? = null,
    val makhdoomProfile: MakhdoomProfileRequest? = null,
    val parentProfile: ParentProfileRequest? = null,
    val khademProfile: KhademProfileRequest? = null,
    val adminKhademProfile: AdminKhademProfileRequest? = null,
    val kahenProfile: KahenProfileRequest? = null,
    val deaconsSchoolRecord: DeaconsSchoolRecordRequest? = null
)